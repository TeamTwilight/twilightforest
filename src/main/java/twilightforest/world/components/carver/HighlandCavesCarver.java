package twilightforest.world.components.carver;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import twilightforest.util.landmarks.LegacyLandmarkPlacements;

import java.util.Optional;

public record HighlandCavesCarver(
	HeightProvider y,
	FloatProvider yScale,
	HolderSet<Block> replaceable,
	FloatProvider horizontalRadiusMultiplier,
	FloatProvider verticalRadiusMultiplier,
	FloatProvider floorLevel,
	Optional<CaveWalls> walls
) implements BranchingCaveCarver {

	public static final MapCodec<HighlandCavesCarver> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		HeightProvider.CODEC.fieldOf("y").forGetter(HighlandCavesCarver::y),
		FloatProviders.CODEC.fieldOf("yScale").forGetter(HighlandCavesCarver::yScale),
		RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("replaceable").forGetter(HighlandCavesCarver::replaceable),
		FloatProviders.CODEC.fieldOf("horizontal_radius_multiplier").forGetter(HighlandCavesCarver::horizontalRadiusMultiplier),
		FloatProviders.CODEC.fieldOf("vertical_radius_multiplier").forGetter(HighlandCavesCarver::verticalRadiusMultiplier),
		FloatProviders.codec(-1.0F, 1.0F).fieldOf("floor_level").forGetter(HighlandCavesCarver::floorLevel),
		CaveWalls.CODEC.optionalFieldOf("walls").forGetter(HighlandCavesCarver::walls)
	).apply(i, HighlandCavesCarver::new));

	@Override
	public MapCodec<HighlandCavesCarver> codec() {
		return MAP_CODEC;
	}

	@Override
	public boolean isStartChunk(RandomSource random) {
		// Highland caves instead spawn when the troll caves structure is nearby, and with special location rules
		return true;
	}

	@Override
	public boolean skipSource(ChunkPos sourceChunkPos) {
		// If highlands, enforces a binary grid (diagonal range of 4 chunks) of possible placements around the structure center, with center being one of the zero tiles
		return (Mth.clamp(LegacyLandmarkPlacements.manhattanDistanceFromLandmarkCenter(sourceChunkPos.x(), sourceChunkPos.z()), 0, 0b11) & 0b1) == 1;
	}

	@Override
	public int caveCount(RandomSource random) {
		return random.nextInt(2);
	}

	@Override
	public boolean rollRoom(RandomSource random) {
		return true;
	}
}
