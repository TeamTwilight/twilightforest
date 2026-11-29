package twilightforest.world.components.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

import java.util.Optional;

public record TFCavesCarver(
	float probability,
	HeightProvider y,
	FloatProvider yScale,
	HolderSet<Block> replaceable,
	FloatProvider horizontalRadiusMultiplier,
	FloatProvider verticalRadiusMultiplier,
	FloatProvider floorLevel,
	Optional<CaveWalls> walls
) implements BranchingCaveCarver {

	public static final MapCodec<TFCavesCarver> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter(TFCavesCarver::probability),
		HeightProvider.CODEC.fieldOf("y").forGetter(TFCavesCarver::y),
		FloatProviders.CODEC.fieldOf("yScale").forGetter(TFCavesCarver::yScale),
		RegistryCodecs.holderSet(Registries.BLOCK).fieldOf("replaceable").forGetter(TFCavesCarver::replaceable),
		FloatProviders.CODEC.fieldOf("horizontal_radius_multiplier").forGetter(TFCavesCarver::horizontalRadiusMultiplier),
		FloatProviders.CODEC.fieldOf("vertical_radius_multiplier").forGetter(TFCavesCarver::verticalRadiusMultiplier),
		FloatProviders.codec(-1.0F, 1.0F).fieldOf("floor_level").forGetter(TFCavesCarver::floorLevel),
		CaveWalls.CODEC.optionalFieldOf("walls").forGetter(TFCavesCarver::walls)
	).apply(i, TFCavesCarver::new));

	@Override
	public MapCodec<TFCavesCarver> codec() {
		return MAP_CODEC;
	}

	@Override
	public boolean isStartChunk(RandomSource random) {
		return random.nextFloat() <= probability;
	}

	@Override
	public boolean skipSource(ChunkPos sourceChunkPos) {
		return false;
	}

	@Override
	public int caveCount(RandomSource random) {
		return random.nextInt(4);
	}

	@Override
	public boolean rollRoom(RandomSource random) {
		return random.nextInt(4) == 0;
	}
}
