package twilightforest.world.components.carver;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.neoforged.neoforge.common.Tags;

import java.util.Locale;

public sealed interface CaveWalls permits CaveWalls.RoofAndSides, CaveWalls.Scatter {

	Codec<CaveWalls> CODEC = Rule.CODEC.dispatch("rule", CaveWalls::rule, Rule::codec);

	Rule rule();

	BlockStateProvider provider();

	boolean shouldPlace(ChunkAccess chunk, BlockAwareCarver carver, Direction facing, BlockPos pos, RandomSource random);

	final class RoofAndSides implements CaveWalls {

		public static final MapCodec<RoofAndSides> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BlockStateProvider.DIRECT_CODEC.fieldOf("provider").forGetter(RoofAndSides::provider),
			Codec.FLOAT.optionalFieldOf("noise_scale", 0.25F).forGetter(RoofAndSides::noiseScale),
			Codec.FLOAT.optionalFieldOf("noise_threshold", 0.5F).forGetter(RoofAndSides::noiseThreshold)
		).apply(i, RoofAndSides::new));

		private final BlockStateProvider provider;

		private final float noiseScale;

		private final float noiseThreshold;

		private final PerlinNoise noise;

		public RoofAndSides(BlockStateProvider provider, float noiseScale, float noiseThreshold) {
			this.provider = provider;
			this.noiseScale = noiseScale;
			this.noiseThreshold = noiseThreshold;

			// TODO: This is no longer true but getting the actual seed might be more involved and I don't feel like doing it right now
			// Since this object is constructed on game bootup instead of world creation, we can't use world seed
			// Making a different random one each bootup will only screw up determinism, and across separate sessions chunkgen will produce discontinuous noise edges
			// We only need the noise for one thing anyway, and that's placing dirt
			noise = new PerlinNoise(new LegacyRandomSource(6972119253061020355L));
		}

		@Override
		public Rule rule() {
			return Rule.ROOF_AND_SIDES;
		}

		@Override
		public BlockStateProvider provider() {
			return provider;
		}

		@Override
		public boolean shouldPlace(ChunkAccess chunk, BlockAwareCarver carver, Direction facing, BlockPos pos, RandomSource random) {
			if (facing != Direction.DOWN && (facing == Direction.UP || chunk.getBlockState(pos.above()).isAir() || checkNoiseThreshold(pos))) { //here's the code for making dirt roofs. Enjoy :)
				// Dirt is never placed below, always on roof, and typically to the sides

				BlockState neighboringBlock = chunk.getBlockState(pos);

				return neighboringBlock.is(BlockTags.BASE_STONE_OVERWORLD) || neighboringBlock.getFluidState().is(Tags.Fluids.WATER);
			}

			return false;
		}

		private float noiseScale() {
			return noiseScale;
		}

		private float noiseThreshold() {
			return noiseThreshold;
		}

		private boolean checkNoiseThreshold(BlockPos pos) {
			double value = noise.get(pos.getX() * noiseScale, pos.getY() * noiseScale, pos.getZ() * noiseScale);

			// Noise outputs values between -1 to 1, we must normalize it using n * 0.5 + 0.5
			return value * 0.5 + 0.5 > noiseThreshold;
		}
	}

	record Scatter(BlockStateProvider provider, int chance) implements CaveWalls {

		public static final MapCodec<Scatter> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			BlockStateProvider.DIRECT_CODEC.fieldOf("provider").forGetter(Scatter::provider),
			ExtraCodecs.POSITIVE_INT.optionalFieldOf("chance", 4).forGetter(Scatter::chance)
		).apply(i, Scatter::new));

		@Override
		public Rule rule() {
			return Rule.SCATTER;
		}

		@Override
		public boolean shouldPlace(ChunkAccess chunk, BlockAwareCarver carver, Direction facing, BlockPos pos, RandomSource random) {
			return random.nextInt(chance) == 0 && carver.canReplaceBlock(chunk.getBlockState(pos));
		}
	}

	enum Rule implements StringRepresentable {
		ROOF_AND_SIDES,
		SCATTER;

		public static final Codec<Rule> CODEC = StringRepresentable.fromEnum(Rule::values);

		public MapCodec<? extends CaveWalls> codec() {
			return switch (this) {
				case ROOF_AND_SIDES -> RoofAndSides.MAP_CODEC;
				case SCATTER -> Scatter.MAP_CODEC;
			};
		}

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}
}
