package twilightforest.world.components.structures.util;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.profiling.jfr.callback.ProfiledDuration;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.jspecify.annotations.Nullable;
import twilightforest.world.components.structures.start.TFStructureStart;

import java.util.Optional;
import java.util.function.Predicate;

public abstract class ConquerableStructure extends LandmarkStructure implements CustomStructureData {
	public ConquerableStructure(Optional<DecorationConfig> decorationConfig, boolean centerInChunk, Optional<Holder<MapDecorationType>> structureIcon, StructureSettings structureSettings) {
		super(decorationConfig, centerInChunk, structureIcon, structureSettings);
	}

	// [VANILLA COPY] Structure.generate
	//  StructureStart construction swapped for TFStructureStart construction
	@Override
	@Nullable
	public StructureStart generate(Holder<Structure> selected, ResourceKey<Level> dimension, HolderGetter.Provider registryAccess, ChunkGenerator chunkGen, BiomeSource biomeSource, Climate.Sampler climateSampler, RandomState randomState, StructureTemplateManager templateManager, long seed, ChunkPos chunkPos, LevelHeightAccessor heightAccessor, Predicate<Holder<Biome>> isValidBiome) {
		ProfiledDuration profiled = JvmProfiler.INSTANCE.onStructureGenerate(chunkPos, dimension, selected);
		GenerationContext context = new GenerationContext(registryAccess, chunkGen, biomeSource, climateSampler, randomState, templateManager, seed, chunkPos, heightAccessor, isValidBiome);
		Optional<GenerationStub> generation = findValidGenerationPoint(context);
		if (generation.isPresent()) {
			PiecesContainer pieces = generation.get().getPiecesBuilder().build();
			if (pieces != null) {
				StructureStart start = createStart(chunkPos, generation.get(), pieces);
				if (profiled != null) {
					profiled.finish(true);
				}

				return start;
			}
		}

		if (profiled != null) {
			profiled.finish(false);
		}

		return null;
	}

	protected StructureStart createStart(ChunkPos chunkPos, GenerationStub generationStub, PiecesContainer pieces) {
		return new TFStructureStart(this, chunkPos, 0, pieces);
	}
}
