package twilightforest.world.components.carver;

import com.google.common.base.Suppliers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.chunk.CarvingMask.Filter;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class TFCarverBlockOutput implements CarverOutput, BlockCarver {

	private final BlockAwareCarver carver;

	private final CarverOutput mask;

	private final ChunkAccess chunk;

	private final WorldGenerationContext context;

	@Nullable
	private final Filter filter;

	private final NoiseChunk noiseChunk;

	private final Aquifer aquifer;

	private final RandomState randomState;

	@Nullable
	private final WorldGenRegion level;

	private final MaterialRule materialRule;

	private final PositionalRandomFactory oreRandom;

	private final Supplier<Function<BlockPos, Holder<Biome>>> biomeGetter;

	public TFCarverBlockOutput(BlockAwareCarver carver, CarverOutput mask, ChunkGenerator generator, ChunkAccess chunk, Blender blender, NoiseChunk noiseChunk, RandomState randomState, BiomeManager biomeManager, @Nullable WorldGenRegion level, MaterialRule materialRule) {
		this.carver = carver;
		this.mask = mask;
		this.chunk = chunk;
		this.noiseChunk = noiseChunk;
		this.randomState = randomState;
		this.level = level;
		this.materialRule = materialRule;
		aquifer = noiseChunk.aquifer();
		context = new WorldGenerationContext(generator, chunk.getHeightAccessorForGeneration());
		filter = blender.getCarvingFilter();
		oreRandom = randomState.getOrCreateRandomFactory(Identifier.withDefaultNamespace("ore"));
		biomeGetter = Suppliers.memoize(() -> biomeManager.withDifferentSource(generator.getBiomeSource().createUncachedResolver(randomState))::getBiome);
	}

	@Override
	public void carve(int x, int y, int z) {
		mask.carve(x, y, z);
	}

	@Override
	public int minY() {
		return mask.minY();
	}

	@Override
	public int maxY() {
		return mask.maxY();
	}

	@Override
	public void carve(int x, int y, int z, MutableBoolean isSurface) {
		if (filter != null && filter.test(x, y, z))
			return;

		BlockPos pos = new BlockPos(chunk.getPos().getBlockX(x), y, chunk.getPos().getBlockZ(z));
		BlockState stateBeforeReplacement = chunk.getBlockState(pos);
		if (stateBeforeReplacement.is(Blocks.GRASS_BLOCK) || stateBeforeReplacement.is(Blocks.MYCELIUM) || stateBeforeReplacement.is(Blocks.PODZOL) || stateBeforeReplacement.is(Blocks.DIRT_PATH)) {
			isSurface.setTrue();
		}

		// We don't want caves to go so far down you can see bedrock, so lets stop them right before
		if (pos.getY() < chunk.getMinY() + 6)
			return;

		if (!carver.canReplaceBlock(stateBeforeReplacement))
			return;

		BlockState blockStateToPlace = aquifer.computeSubstance(pos.getX(), pos.getY(), pos.getZ(), 0.0);
		if (blockStateToPlace == null)
			return;

		boolean blockPlaced = chunk.setBlockState(pos, blockStateToPlace) != null;
		if (aquifer.shouldScheduleFluidUpdate() && !blockStateToPlace.getFluidState().isEmpty()) {
			chunk.markPosForPostProcessing(pos);
		}

		if (isSurface.isTrue()) {
			BlockPos posDown = pos.relative(Direction.DOWN);
			if (chunk.getBlockState(posDown).is(Blocks.DIRT)) {
				@SuppressWarnings("deprecation") Optional<BlockState> topMaterial = randomState.surfaceSystem().topMaterial(
					materialRule,
					randomState,
					context,
					biomeGetter.get(),
					chunk,
					noiseChunk.cachingSamplers(),
					posDown,
					!blockStateToPlace.getFluidState().isEmpty()
				);
				topMaterial.ifPresent(state -> {
					chunk.setBlockState(posDown, state);
					if (!state.getFluidState().isEmpty()) {
						chunk.markPosForPostProcessing(posDown);
					}
				});
			}
		}

		if (blockPlaced && level != null) {
			BlockPos chunkOrigin = chunk.getPos().getWorldPosition();
			RandomSource randomFromPos = oreRandom.at(pos);
			carver.walls().ifPresent(walls -> postCarveBlock(level, walls, pos, randomFromPos, chunkOrigin));
		}
	}

	private boolean isInsideChunk(BlockPos relative, BlockPos chunkOrigin) {
		int deltaX = relative.getX() - chunkOrigin.getX();
		int deltaZ = relative.getZ() - chunkOrigin.getZ();
		return deltaX >= 0 && deltaZ >= 0 && deltaX <= 15 && deltaZ <= 15;
	}

	private void postCarveBlock(WorldGenRegion level, CaveWalls walls, BlockPos pos, RandomSource rand, BlockPos chunkOrigin) {
		for (Direction facing : Direction.values()) {
			BlockPos directionalRelative = pos.relative(facing);
			if (!isInsideChunk(directionalRelative, chunkOrigin))
				continue;

			if (walls.shouldPlace(chunk, carver, facing, directionalRelative, rand))
				chunk.setBlockState(directionalRelative, walls.provider().getState(level, rand, directionalRelative));
		}
	}
}
