package twilightforest.world.components.carver;

import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class DeferredCarvingMask extends CarvingMask {

	private final List<DeferredCarve> deferredCarves = new ArrayList<>();

	public DeferredCarvingMask(int minY, int maxY) {
		super(minY, maxY);
	}

	public void defer(BlockAwareCarver carver, long seed, ChunkPos sourceChunkPos) {
		deferredCarves.add(new DeferredCarve(carver, seed, sourceChunkPos));
	}

	@Override
	public boolean isEmpty() {
		return super.isEmpty() && deferredCarves.isEmpty();
	}

	public void replay(NoiseBasedChunkGenerator generator, ChunkAccess chunk, Blender blender, RandomState randomState, @Nullable WorldGenRegion level, Set<Holder<Biome>> possibleBiomes, NoiseChunk noiseChunk) {
		if (deferredCarves.isEmpty())
			return;

		MaterialRuleContext ruleContext = new MaterialRuleContext(randomState.materialSystem(), randomState, noiseChunk.volumeWithBlocks(), noiseChunk.cachingSamplers(), chunk, possibleBiomes);
		Supplier<RuleEvaluator> ruleEvaluator = Suppliers.memoize(() -> generator.generatorSettings().value().materialRule().value().compile(ruleContext));

		for (DeferredCarve deferredCarve : deferredCarves) {
			TFCarverBlockOutput output = new TFCarverBlockOutput(deferredCarve.carver(), this, chunk, blender.getCarvingFilter(), noiseChunk, randomState, ruleContext, ruleEvaluator, level);
			deferredCarve.carver().carve(randomState.verticalAnchors(), RandomSource.create(deferredCarve.seed()), chunk.getPos(), deferredCarve.sourceChunkPos(), output);
		}
	}

	private record DeferredCarve(BlockAwareCarver carver, long seed, ChunkPos sourceChunkPos) {
	}
}
