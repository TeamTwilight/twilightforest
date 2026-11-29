package twilightforest.datagen.data.world;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.UniformFloat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.feature.stateproviders.NoiseProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.heightproviders.BiasedToBottomHeight;
import net.minecraft.world.level.levelgen.heightproviders.UniformHeight;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import twilightforest.init.TFBlocks;
import twilightforest.init.TFCaveCarvers;
import twilightforest.tags.TFBlockTags;
import twilightforest.world.components.carver.CaveWalls;
import twilightforest.world.components.carver.HighlandCavesCarver;
import twilightforest.world.components.carver.TFCavesCarver;

import java.util.List;
import java.util.Optional;

public class TFCaveCarverGenerator {

	public static void bootstrap(BootstrapContext<WorldCarver> context) {
		HolderGetter<Block> blocks = context.lookup(Registries.BLOCK);
		context.register(TFCaveCarvers.TFCAVES_CONFIGURED, new TFCavesCarver(
			0.1F,
			UniformHeight.of(VerticalAnchor.aboveBottom(16), VerticalAnchor.absolute(-8)),
			ConstantFloat.of(0.6F),
			blocks.getOrThrow(TFBlockTags.CARVER_REPLACEABLES),
			ConstantFloat.of(1.05F),
			ConstantFloat.of(1.05F),
			ConstantFloat.of(-0.7F),
			Optional.of(new CaveWalls.RoofAndSides(
				new NoiseProvider(
					6972119253061020355L,
					NormalNoise.createParity(0, 1.0),
					0.5F,
					List.of(
						Blocks.DIRT.defaultBlockState(),
						Blocks.DIRT.defaultBlockState(),
						Blocks.ROOTED_DIRT.defaultBlockState(),
						Blocks.DIRT.defaultBlockState(),
						Blocks.DIRT.defaultBlockState(),
						Blocks.COARSE_DIRT.defaultBlockState(),
						Blocks.DIRT.defaultBlockState(),
						Blocks.DIRT.defaultBlockState()
					)
				),
				0.25F,
				0.5F
			))
		));

		context.register(TFCaveCarvers.HIGHLANDCAVES_CONFIGURED, new HighlandCavesCarver(
			BiasedToBottomHeight.of(VerticalAnchor.absolute(8), VerticalAnchor.absolute(32), 16),
			ConstantFloat.of(0.6f),
			blocks.getOrThrow(TFBlockTags.CARVER_REPLACEABLES),
			UniformFloat.of(1.1f, 1.3f),
			ConstantFloat.of(1.1f),
			UniformFloat.of(-0.9F, -0.65F),
			Optional.of(new CaveWalls.Scatter(
				new WeightedStateProvider(WeightedList.<BlockState>builder()
					.add(TFBlocks.TROLLSTEINN.value().defaultBlockState(), 1)
					.add(Blocks.STONE.defaultBlockState(), 3)
				),
				4
			))
		));
	}

}
