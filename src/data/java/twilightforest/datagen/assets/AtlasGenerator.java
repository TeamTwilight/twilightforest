package twilightforest.datagen.assets;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.client.renderer.texture.atlas.sources.SingleFile;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;
import twilightforest.TwilightForestMod;
import twilightforest.client.MagicPaintingAtlasInfo;
import twilightforest.entity.MagicPaintingVariant;
import twilightforest.init.TFTrimMaterials;
import twilightforest.init.custom.MagicPaintingVariants;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class AtlasGenerator extends SpriteSourceProvider {

	public AtlasGenerator(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
		super(output, provider, TwilightForestMod.ID);
	}

	@Override
	protected void gather() {
		atlas(AtlasIds.SHIELD_PATTERNS).addSource(new SingleFile(TwilightForestMod.prefix("entity/knightmetal_shield"), Optional.of(TwilightForestMod.prefix("entity/shield/knightmetal_shield"))));
		atlas(MagicPaintingAtlasInfo.ATLAS_INFO_LOCATION).addSource(new SingleFile(MagicPaintingAtlasInfo.BACK_SPRITE_LOCATION, Optional.empty()));

		MagicPaintingVariants.MAGIC_PAINTING_ATLAS_HELPER.forEach((location, parallaxVariant) -> {
			location = location.withPrefix(MagicPaintingAtlasInfo.MAGIC_PAINTING_PATH + "/");
			for (MagicPaintingVariant.Layer layer : parallaxVariant.layers()) {
				atlas(MagicPaintingAtlasInfo.ATLAS_INFO_LOCATION).addSource(new SingleFile(location.withSuffix("/" + layer.path()), Optional.empty()));
			}
		});

		Identifier trimPalette = Identifier.withDefaultNamespace("trim_base");
		Map<String, Identifier> trimPermutations = trimPermutations();
		atlas(AtlasIds.ITEMS).addSource(new PalettedPermutations(
			List.of(
				ItemModelGenerators.TRIM_PREFIX_HELMET,
				ItemModelGenerators.TRIM_PREFIX_CHESTPLATE,
				ItemModelGenerators.TRIM_PREFIX_LEGGINGS,
				ItemModelGenerators.TRIM_PREFIX_BOOTS
			),
			trimPalette,
			trimPermutations
		));
	}

	private Map<String, Identifier> trimPermutations() {
		return ImmutableMap.of(
			"ironwood", TFTrimMaterials.IRONWOOD_PALETTE,
			"steeleaf", TFTrimMaterials.STEELEAF_PALETTE,
			"knightmetal", TFTrimMaterials.KNIGHTMETAL_PALETTE,
			"fiery", TFTrimMaterials.FIERY_PALETTE,
			"naga_scale", TFTrimMaterials.NAGA_SCALE_PALETTE,
			"carminite", TFTrimMaterials.CARMINITE_PALETTE
		);
	}
}
