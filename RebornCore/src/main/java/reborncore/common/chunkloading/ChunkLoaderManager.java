/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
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

package reborncore.common.chunkloading;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import reborncore.RebornCore;
import reborncore.common.network.NetworkManager;
import reborncore.common.network.clientbound.ChunkSyncPayload;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// This does not do the actual chunk loading, just keeps track of what chunks the chunk loader has loaded
public class ChunkLoaderManager extends PersistentState {
	public static final PersistentState.Type<ChunkLoaderManager> TYPE = new Type<>(ChunkLoaderManager::new, ChunkLoaderManager::fromTag, null);

	public static Codec<List<LoadedChunk>> CODEC = Codec.list(LoadedChunk.CODEC);

	private static final ChunkTicketType<ChunkPos> CHUNK_LOADER = ChunkTicketType.create("reborncore:chunk_loader", Comparator.comparingLong(ChunkPos::toLong));
	private static final String KEY = "reborncore_chunk_loader";
	private static final int RADIUS = 1;

	/**
	 * Ticks between orphan sweeps. Ten seconds: frequent enough that a stale entry
	 * stops keeping its chunk loaded within a few seconds of the world loading,
	 * rare enough that the sweep is invisible next to the chunk ticking itself.
	 */
	private static final int PRUNE_INTERVAL_TICKS = 200;

	public ChunkLoaderManager() {
	}

	public static ChunkLoaderManager get(World world) {
		ServerWorld serverWorld = (ServerWorld) world;
		return serverWorld.getPersistentStateManager().getOrCreate(TYPE, KEY);
	}

	private final List<LoadedChunk> loadedChunks = new ArrayList<>();

	public static ChunkLoaderManager fromTag(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
		ChunkLoaderManager chunkLoaderManager = new ChunkLoaderManager();

		chunkLoaderManager.loadedChunks.clear();

		List<LoadedChunk> chunks = CODEC.parse(NbtOps.INSTANCE, tag.getList("loadedchunks", NbtElement.COMPOUND_TYPE))
				.result()
				.orElse(Collections.emptyList());

		chunkLoaderManager.loadedChunks.addAll(chunks);

		return chunkLoaderManager;
	}

	@Override
	public NbtCompound writeNbt(NbtCompound compoundTag, RegistryWrapper.WrapperLookup registryLookup) {
		CODEC.encodeStart(NbtOps.INSTANCE, loadedChunks)
				.result()
				.ifPresent(tag -> compoundTag.put("loadedchunks", tag));
		return compoundTag;
	}

	public Optional<LoadedChunk> getLoadedChunk(World world, ChunkPos chunkPos, BlockPos chunkLoader){
		return loadedChunks.stream()
			.filter(loadedChunk -> loadedChunk.world().equals(getWorldName(world)))
			.filter(loadedChunk -> loadedChunk.chunk().equals(chunkPos))
			.filter(loadedChunk -> loadedChunk.chunkLoader().equals(chunkLoader))
			.findFirst();
	}

	public Optional<LoadedChunk> getLoadedChunk(World world, ChunkPos chunkPos){
		return loadedChunks.stream()
			.filter(loadedChunk -> loadedChunk.world().equals(getWorldName(world)))
			.filter(loadedChunk -> loadedChunk.chunk().equals(chunkPos))
			.findFirst();
	}

	public List<LoadedChunk> getLoadedChunks(World world, BlockPos chunkLoader){
		return loadedChunks.stream()
			.filter(loadedChunk -> loadedChunk.world().equals(getWorldName(world)))
			.filter(loadedChunk -> loadedChunk.chunkLoader().equals(chunkLoader))
			.collect(Collectors.toList());
	}

	public boolean isChunkLoaded(World world, ChunkPos chunkPos, BlockPos chunkLoader){
		return getLoadedChunk(world, chunkPos, chunkLoader).isPresent();
	}

	public boolean isChunkLoaded(World world, ChunkPos chunkPos){
		return getLoadedChunk(world, chunkPos).isPresent();
	}


	public void loadChunk(World world, ChunkPos chunkPos, BlockPos chunkLoader, String player){
		// Registering the same chunk twice is a no-op, not an error. This used to
		// throw, and because the caller runs inside tickBlockEntities - which has
		// no exception handler - a single duplicate took the whole server down.
		// A machine reloading after a restart is exactly the case that produces a
		// duplicate: its in-memory bookkeeping is empty while this manager has
		// already restored the entries from disk.
		if (isChunkLoaded(world, chunkPos, chunkLoader)) {
			return;
		}
		LoadedChunk loadedChunk = new LoadedChunk(chunkPos, getWorldName(world), player, chunkLoader);
		loadedChunks.add(loadedChunk);

		loadChunk((ServerWorld) world, loadedChunk);

		markDirty();
	}

	public void unloadChunkLoader(World world, BlockPos chunkLoader){
		getLoadedChunks(world, chunkLoader).forEach(loadedChunk -> unloadChunk(world, loadedChunk.chunk(), chunkLoader));
	}

	public void unloadChunk(World world, ChunkPos chunkPos, BlockPos chunkLoader){
		Optional<LoadedChunk> optionalLoadedChunk = getLoadedChunk(world, chunkPos, chunkLoader);
		// Unloading something that is not registered is a no-op. The callers are
		// machine lifecycle hooks, which run twice for an ordinary break (once from
		// onBreak, once from markRemoved when the chunk drops the block entity), so
		// throwing here would crash on every second break.
		if (optionalLoadedChunk.isEmpty()) {
			return;
		}

		LoadedChunk loadedChunk = optionalLoadedChunk.get();

		loadedChunks.remove(loadedChunk);

		if(!isChunkLoaded(world, loadedChunk.chunk())){
			final ServerChunkManager serverChunkManager = ((ServerWorld) world).getChunkManager();
			serverChunkManager.removeTicket(ChunkLoaderManager.CHUNK_LOADER, loadedChunk.chunk(), RADIUS, loadedChunk.chunk());
		}
		markDirty();
	}

	/**
	 * Re-applies the chunk tickets of this world after it loads.
	 * <p>
	 * Only entries belonging to {@code world} are registered: chunk tickets live
	 * in a per-world ticket manager, so replaying a nether loader's chunks into
	 * the overworld would both keep the wrong chunks loaded and leave the nether
	 * ones unprotected.
	 *
	 * @param world {@link ServerWorld} the world that just loaded
	 */
	public void onServerWorldLoad(ServerWorld world) {
		Identifier worldName = getWorldName(world);
		loadedChunks.stream()
			.filter(loadedChunk -> loadedChunk.world().equals(worldName))
			.forEach(loadedChunk -> loadChunk(world, loadedChunk));
	}

	public void onServerWorldTick(ServerWorld world) {
		if (!loadedChunks.isEmpty()) {
			world.resetIdleTimeout();
		}
		if (loadedChunks.isEmpty() || world.getTime() % PRUNE_INTERVAL_TICKS != 0) {
			return;
		}
		pruneOrphans(world);
	}

	/**
	 * Drops entries whose owning block entity no longer exists.
	 * <p>
	 * Earlier versions could leave an entry behind whenever a machine was removed
	 * without its cleanup hook running - an explosion, a {@code /setblock}, or a
	 * crash during shutdown. Those entries survived in the save file and kept
	 * their chunks force-loaded forever, with nothing left in the world able to
	 * release them. New removals are handled by the block entities themselves;
	 * this sweep only exists to clean up what older saves already contain.
	 * <p>
	 * Entries whose loader chunk is not loaded are skipped rather than deleted: an
	 * unloaded chunk answers "no block entity here" for a perfectly healthy
	 * machine, and this runs every few seconds, so the next sweep catches it.
	 * <p>
	 * Public so the sweep can be driven directly from a game test; the tick hook
	 * above is its only caller in normal play.
	 *
	 * @param world {@link ServerWorld} the world being swept
	 */
	public void pruneOrphans(ServerWorld world) {
		Identifier worldName = getWorldName(world);
		List<LoadedChunk> orphans = new ArrayList<>();

		for (LoadedChunk loadedChunk : loadedChunks) {
			if (!loadedChunk.world().equals(worldName)) {
				continue;
			}
			BlockPos loaderPos = loadedChunk.chunkLoader();
			if (!world.getChunkManager().isChunkLoaded(loaderPos.getX() >> 4, loaderPos.getZ() >> 4)) {
				continue;
			}
			if (!(world.getBlockEntity(loaderPos) instanceof ChunkLoaderOwner)) {
				orphans.add(loadedChunk);
			}
		}

		if (orphans.isEmpty()) {
			return;
		}
		for (LoadedChunk orphan : orphans) {
			unloadChunk(world, orphan.chunk(), orphan.chunkLoader());
		}
		RebornCore.LOGGER.info("Released {} orphaned force-loaded chunk(s) in {}", orphans.size(), worldName);
	}

	public static Identifier getWorldName(World world){
		return world.getRegistryKey().getValue();
	}

	public static RegistryKey<World> getDimensionRegistryKey(World world){
		return world.getRegistryKey();
	}

	public void syncChunkLoaderToClient(ServerPlayerEntity serverPlayerEntity, BlockPos chunkLoader){
		syncToClient(serverPlayerEntity, loadedChunks.stream().filter(loadedChunk -> loadedChunk.chunkLoader().equals(chunkLoader)).collect(Collectors.toList()));
	}

	public void syncAllToClient(ServerPlayerEntity serverPlayerEntity) {
		syncToClient(serverPlayerEntity, loadedChunks);
	}

	public void clearClient(ServerPlayerEntity serverPlayerEntity) {
		syncToClient(serverPlayerEntity, Collections.emptyList());
	}

	public void syncToClient(ServerPlayerEntity serverPlayerEntity, List<LoadedChunk> chunks) {
		NetworkManager.sendToPlayer(new ChunkSyncPayload(chunks), serverPlayerEntity);
	}

	private void loadChunk(ServerWorld world, LoadedChunk loadedChunk) {
		ChunkPos chunkPos = loadedChunk.chunk();
		world.getChunkManager().addTicket(ChunkLoaderManager.CHUNK_LOADER, chunkPos, RADIUS, chunkPos);
	}

	public record LoadedChunk(ChunkPos chunk, Identifier world, String player, BlockPos chunkLoader) {
		public static Codec<ChunkPos> CHUNK_POS_CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					Codec.INT.fieldOf("x").forGetter(p -> p.x),
					Codec.INT.fieldOf("z").forGetter(p -> p.z)
				)
				.apply(instance, ChunkPos::new));

		public static Codec<LoadedChunk> CODEC = RecordCodecBuilder.create(instance ->
			instance.group(
					CHUNK_POS_CODEC.fieldOf("chunk").forGetter(LoadedChunk::chunk),
					Identifier.CODEC.fieldOf("world").forGetter(LoadedChunk::world),
					Codec.STRING.fieldOf("player").forGetter(LoadedChunk::player),
					BlockPos.CODEC.fieldOf("chunkLoader").forGetter(LoadedChunk::chunkLoader)
				)
				.apply(instance, LoadedChunk::new));

		public static PacketCodec<ByteBuf, ChunkPos> CHUNK_POS_PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.INTEGER, chunkPos -> chunkPos.x,
			PacketCodecs.INTEGER, chunkPos -> chunkPos.z,
			ChunkPos::new
		);

		public static PacketCodec<ByteBuf, LoadedChunk> PACKET_CODEC = PacketCodec.tuple(
			CHUNK_POS_PACKET_CODEC, LoadedChunk::chunk,
			Identifier.PACKET_CODEC, LoadedChunk::world,
			PacketCodecs.STRING, LoadedChunk::player,
			BlockPos.PACKET_CODEC, LoadedChunk::chunkLoader,
			LoadedChunk::new
		);

		public LoadedChunk {
			Validate.isTrue(!StringUtils.isBlank(player), "Player cannot be blank");
		}
	}
}
