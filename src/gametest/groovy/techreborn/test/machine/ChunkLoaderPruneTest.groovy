/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TechReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package techreborn.test.machine

import net.minecraft.test.GameTest
import net.minecraft.util.math.BlockPos
import net.minecraft.util.math.ChunkPos
import reborncore.common.chunkloading.ChunkLoaderManager
import techreborn.init.TRContent
import techreborn.test.TRGameTest
import techreborn.test.TRTestContext

/**
 * Exercises the orphan sweep of {@link ChunkLoaderManager}: entries left behind by
 * an older save - or by a machine that died without running its cleanup hook -
 * must be released instead of keeping their chunks force-loaded forever.
 */
class ChunkLoaderPruneTest extends TRGameTest {

	@GameTest(templateName = "fabric-gametest-api-v1:empty", tickLimit = 60)
	def testOrphanIsReleased(TRTestContext context) {
		def world = context.getWorld()
		// A position in this structure's chunk that holds no block entity at all.
		def loaderPos = context.getAbsolutePos(new BlockPos(0, 1, 0))
		def chunkPos = new ChunkPos(loaderPos)
		ChunkLoaderManager manager = ChunkLoaderManager.get(world)

		manager.loadChunk(world, chunkPos, loaderPos, "gametest")
		if (!manager.isChunkLoaded(world, chunkPos, loaderPos)) {
			context.throwGameTestException("Entry should be registered before the sweep")
		}

		manager.pruneOrphans(world)
		if (manager.isChunkLoaded(world, chunkPos, loaderPos)) {
			context.throwGameTestException("Entry pointing at no block entity should have been released")
		}
		context.addInstantFinalTask({})
	}

	@GameTest(templateName = "fabric-gametest-api-v1:empty", tickLimit = 60)
	def testLiveLoaderIsKept(TRTestContext context) {
		def world = context.getWorld()
		def loaderPos = context.getAbsolutePos(new BlockPos(0, 1, 0))
		def chunkPos = new ChunkPos(loaderPos)

		// A real chunk loader: it implements ChunkLoaderOwner, so the sweep must
		// treat its entries as live even though the machine is not ticking.
		context.setBlockState(new BlockPos(0, 1, 0), TRContent.Machine.CHUNK_LOADER.block)

		context.waitAndRun(5) {
			ChunkLoaderManager manager = ChunkLoaderManager.get(world)
			manager.loadChunk(world, chunkPos, loaderPos, "gametest")
			manager.pruneOrphans(world)
			if (!manager.isChunkLoaded(world, chunkPos, loaderPos)) {
				context.throwGameTestException("Entry owned by a live chunk loader must be kept")
			}
			context.addInstantFinalTask({})
		}
	}
}
