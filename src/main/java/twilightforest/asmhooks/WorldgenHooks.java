package twilightforest.asmhooks;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import org.jspecify.annotations.Nullable;
import twilightforest.init.custom.ChunkBlanketProcessors;
import twilightforest.world.components.carver.DeferredCarvingMask;
import twilightforest.world.components.chunkgenerators.CustomTerrainBeardifier;
import twilightforest.world.components.structures.CustomDensitySource;
import twilightforest.world.components.structures.util.CustomStructureData;

import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"JavadocReference", "unused"})
public class WorldgenHooks {

	/**
	 * <p>{@link twilightforest.asm.transformers.beardifier.InjectCustomTerrainBeardifierDuringCreateNoiseChunkTransformer}</p>
	 *
	 * <p>
	 * Injection point:<br/>
	 * {@link net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator#buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set, NoiseSettings)}
	 * </p>
	 *
	 * <p>Targets: {@link net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator#chunkSamplerFields(ChunkAccess, Blender, StructureManager, DensityVolume)}</p>
	 */
	public static ContextMap gatherCustomTerrain(ContextMap samplerFields, StructureManager structureManager, ChunkAccess chunkAccess, RandomState randomState) {
		ChunkPos chunkPos = chunkAccess.getPos();
		List<StructureStart> structureStarts = structureManager.startsForStructure(chunkPos.x(), chunkPos.z(), s -> s instanceof CustomDensitySource);

		if (structureStarts.isEmpty())
			return samplerFields;

		ObjectArrayList<DensitySampler> customStructureTerraforms = new ObjectArrayList<>(structureStarts.size());

		for (StructureStart structureStart : structureStarts)
			if (structureStart.getStructure() instanceof CustomDensitySource customDensitySource)
				customStructureTerraforms.add(customDensitySource.getStructureTerraformer(chunkPos, structureStart, randomState));

		if (customStructureTerraforms.isEmpty())
			return samplerFields;

		Map<ContextKey<?>, Object> fields = new Reference2ObjectOpenHashMap<>(samplerFields.params);
		fields.put(Beardifier.CONTEXT_KEY, new CustomTerrainBeardifier(samplerFields.getOrDefault(Beardifier.CONTEXT_KEY, Beardifier.EMPTY), customStructureTerraforms));
		return new ContextMap(fields);
	}

	/**
	 * <p>{@link ChunkBlanketingAndCarverReplayTransformer}</p>
	 *
	 * <p>
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator#buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set, NoiseSettings)}
	 * </p>
	 */
	public static void chunkBlanketing(ChunkAccess access, @Nullable WorldGenRegion region) {
		if (region == null)
			return;
		ChunkBlanketProcessors.chunkBlanketing(access, region);
	}

	/**
	 * <p>{@link twilightforest.asm.transformers.conquered.StructureStartLoadTransformer}</p>
	 *
	 * <p>
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.level.levelgen.structure.StructureStart#load(StructurePieceSerializationContext, CompoundTag, long, Structure)}
	 * </p>
	 *
	 * <p>Targets: {@link net.minecraft.world.level.levelgen.structure.StructureStart#StructureStart(Structure, ChunkPos, int, PiecesContainer)}</p>
	 */
	public static StructureStart loadStart(StructureStart start, PiecesContainer piecesContainer, CompoundTag nbt) {
		if (start.getStructure() instanceof CustomStructureData s)
			return s.forDeserialization(start.getStructure(), start.getChunkPos(), start.getReferences(), piecesContainer, nbt);
		return start;
	}

	/**
	 * <p>{@link twilightforest.asm.transformers.carver.CustomWorldCarverTransformer}</p>
	 *
	 * <p>
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator#generateCarvingMask(ChunkAccess, Blender, RandomState, WorldGenRegion, NoiseBiomeResolver, LevelHeightAccessor, VerticalAnchor.Context)}
	 * </p>
	 *
	 * <p>Targets: {@link net.minecraft.world.level.chunk.CarvingMask#CarvingMask(int, int)}</p>
	 */
	public static CarvingMask carvingMask(CarvingMask vanilla) {
		return new DeferredCarvingMask(vanilla.minY(), vanilla.maxY());
	}

	/**
	 * <p>{@link twilightforest.asm.transformers.chunk.ChunkBlanketingAndCarverReplayTransformer}</p>
	 *
	 * <p>
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator#buildTerrain(ChunkAccess, Blender, RandomState, StructureManager, WorldGenRegion, Set, NoiseSettings)}
	 * </p>
	 *
	 * <p>Runs <b>after</b> {@link #chunkBlanketing(ChunkAccess, WorldGenRegion)}</p>
	 */
	public static void replayDeferredCarvers(@Nullable CarvingMask carvingMask, NoiseBasedChunkGenerator generator, ChunkAccess chunk, Blender blender, RandomState randomState, @Nullable WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes, NoiseChunk noiseChunk) {
		if (carvingMask instanceof DeferredCarvingMask deferredCarvingMask)
			deferredCarvingMask.replay(generator, chunk, blender, randomState, carverBiomeRegion, possibleBiomes, noiseChunk);
	}
}
