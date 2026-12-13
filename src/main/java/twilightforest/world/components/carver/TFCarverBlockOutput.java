package twilightforest.world.components.carver;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarverOutput;
import net.minecraft.world.level.chunk.CarvingMask.Filter;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import net.neoforged.neoforge.common.Tags;
import org.apache.commons.lang3.mutable.MutableBoolean;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Supplier;

public class TFCarverBlockOutput implements CarverOutput, BlockCarver {

	private final BlockAwareCarver carver;

	private final CarverOutput mask;

	private final ChunkAccess chunk;

	@Nullable
	private final Filter filter;

	private final NoiseChunk noiseChunk;

	private final MaterialRuleContext ruleContext;

	private final Supplier<RuleEvaluator> ruleEvaluator;

	@Nullable
	private final WorldGenRegion level;

	private final PositionalRandomFactory oreRandom;

	public TFCarverBlockOutput(BlockAwareCarver carver, CarverOutput mask, ChunkAccess chunk, @Nullable Filter filter, NoiseChunk noiseChunk, RandomState randomState, MaterialRuleContext ruleContext, Supplier<RuleEvaluator> ruleEvaluator, @Nullable WorldGenRegion level) {
		this.carver = carver;
		this.mask = mask;
		this.chunk = chunk;
		this.filter = filter;
		this.noiseChunk = noiseChunk;
		this.ruleContext = ruleContext;
		this.ruleEvaluator = ruleEvaluator;
		this.level = level;
		oreRandom = randomState.getOrCreateRandomFactory(Identifier.withDefaultNamespace("ore"));
	}

	@Override
	public void carve(int x, int y, int z) {
		carve(x, y, z, new MutableBoolean(false));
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
		if (filter != null && !filter.test(x, y, z))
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

		BlockPos chunkOrigin = chunk.getPos().getWorldPosition();
		for (Direction facing : Direction.values()) {
			BlockPos relative = pos.relative(facing);
			if (isInsideChunk(relative, chunkOrigin) && chunk.getFluidState(relative).is(Tags.Fluids.WATER)) {
				return; // If replacing this block will expose any neighboring water, then skip the current position param
			}
		}

		BlockState blockStateToPlace = Blocks.CAVE_AIR.defaultBlockState();
		RandomSource randomFromPos = oreRandom.at(pos);

		if (!chunk.getFluidState(pos.above(2)).isEmpty()) // Sand doesn't quite generate until after the carvers, so we must look for liquid above possible sand instead
			blockStateToPlace = randomFromPos.nextBoolean() ? Blocks.ROOTED_DIRT.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState(); // normal dirt will get replaced with sand, special ones are required

		boolean blockPlaced = chunk.setBlockState(pos, blockStateToPlace) != null;

		if (isSurface.isTrue()) {
			BlockPos posDown = pos.relative(Direction.DOWN);
			if (chunk.getBlockState(posDown).is(Blocks.DIRT)) {
				topMaterial(x, z, posDown).ifPresent(state -> {
					chunk.setBlockState(posDown, state);
					if (!state.getFluidState().isEmpty()) {
						chunk.markPosForPostProcessing(posDown);
					}
				});
			}
		}

		if (blockPlaced && level != null)
			carver.walls().ifPresent(walls -> postCarveBlock(level, walls, pos, randomFromPos, chunkOrigin));
	}

	private Optional<BlockState> topMaterial(int x, int z, BlockPos pos) {
		RuleEvaluator evaluator = ruleEvaluator.get();
		NoiseColumn column = noiseChunk.prepareColumn(x, z);
		ruleContext.updateXZ(pos.getX(), pos.getZ(), column.surfaceGradientX(), column.surfaceGradientZ());
		ruleContext.updateY(1, 1, Integer.MIN_VALUE, pos.getY());
		return Optional.ofNullable(evaluator.tryApply(pos.getX(), pos.getY(), pos.getZ()));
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
