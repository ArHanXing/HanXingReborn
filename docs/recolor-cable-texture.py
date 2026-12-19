#!/usr/bin/env python3
"""Recolor a cable texture while keeping its shading.

Usage:
    python3 docs/recolor-cable-texture.py SRC.png DST.png '#RRGGBB' [floor]

The source is painted in the target colour using its luminance, so the existing
highlights and shadows survive. `floor` (default 0.35) lifts the darkest opaque
pixels, which keeps dark base textures (superconductor) from turning almost
black once tinted.
"""
import struct, sys, zlib

def read_png(path):
    data = open(path, 'rb').read()
    assert data[:8] == b'\x89PNG\r\n\x1a\n'
    pos = 8
    idat = b''
    palette = None
    trns = None
    while pos < len(data):
        length, ctype = struct.unpack('>I4s', data[pos:pos+8])
        chunk = data[pos+8:pos+8+length]
        pos += 12 + length
        if ctype == b'IHDR':
            width, height, depth, color, _, _, interlace = struct.unpack('>IIBBBBB', chunk)
        elif ctype == b'PLTE':
            palette = [tuple(chunk[i:i+3]) for i in range(0, len(chunk), 3)]
        elif ctype == b'tRNS':
            trns = list(chunk)
        elif ctype == b'IDAT':
            idat += chunk
        elif ctype == b'IEND':
            break
    assert depth == 8 and interlace == 0, (depth, interlace)
    raw = zlib.decompress(idat)
    bpp = {3: 1, 2: 3, 6: 4}[color]
    stride = width * bpp
    rows = []
    prev = bytearray(stride)
    off = 0
    for _ in range(height):
        ft = raw[off]; off += 1
        line = bytearray(raw[off:off+stride]); off += stride
        if ft == 1:
            for i in range(bpp, stride):
                line[i] = (line[i] + line[i-bpp]) & 0xff
        elif ft == 2:
            for i in range(stride):
                line[i] = (line[i] + prev[i]) & 0xff
        elif ft == 3:
            for i in range(stride):
                left = line[i-bpp] if i >= bpp else 0
                line[i] = (line[i] + ((left + prev[i]) >> 1)) & 0xff
        elif ft == 4:
            for i in range(stride):
                a = line[i-bpp] if i >= bpp else 0
                b = prev[i]
                c = prev[i-bpp] if i >= bpp else 0
                p = a + b - c
                pa, pb, pc = abs(p-a), abs(p-b), abs(p-c)
                pr = a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)
                line[i] = (line[i] + pr) & 0xff
        elif ft != 0:
            raise ValueError(ft)
        prev = line
        rows.append(line)
    # convert to RGBA
    pixels = []
    for y in range(height):
        for x in range(width):
            if color == 3:
                idx = rows[y][x]
                r, g, b = palette[idx]
                a = trns[idx] if trns and idx < len(trns) else 255
            elif color == 2:
                r, g, b = rows[y][x*3:x*3+3]; a = 255
            else:
                r, g, b, a = rows[y][x*4:x*4+4]
            pixels.append((r, g, b, a))
    return width, height, pixels

def write_png(path, width, height, pixels):
    raw = bytearray()
    for y in range(height):
        raw.append(0)
        for x in range(width):
            raw.extend(pixels[y*width + x])
    def chunk(t, d):
        return struct.pack('>I4s', len(d), t) + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    out = b'\x89PNG\r\n\x1a\n'
    out += chunk(b'IHDR', struct.pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0))
    out += chunk(b'IDAT', zlib.compress(bytes(raw), 9))
    out += chunk(b'IEND', b'')
    open(path, 'wb').write(out)

def recolor(src, dst, hexcolor, floor=0.35):
    tr, tg, tb = (int(hexcolor[i:i+2], 16) for i in (1, 3, 5))
    width, height, pixels = read_png(src)
    out = []
    for (r, g, b, a) in pixels:
        if a == 0:
            out.append((0, 0, 0, 0)); continue
        lum = (0.2126*r + 0.7152*g + 0.0722*b) / 255.0
        # keep the source's light/dark structure and paint it in the target colour
        factor = floor + (1.0 - floor) * lum
        out.append((min(255, round(tr*factor)), min(255, round(tg*factor)), min(255, round(tb*factor)), a))
    write_png(dst, width, height, out)

if __name__ == '__main__':
    if len(sys.argv) < 4:
        raise SystemExit('usage: recolor-cable-texture.py SRC DST #RRGGBB [floor]')
    recolor(sys.argv[1], sys.argv[2], sys.argv[3], float(sys.argv[4]) if len(sys.argv) > 4 else 0.35)
