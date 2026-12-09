package twilightforest.client.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.properties.PotionFlaskTintSource;

public final class TFItemTintSources {

	public static final DeferredRegister<MapCodec<? extends ItemTintSource>> ITEM_TINT_SOURCE_TYPES = DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends ItemTintSource>, MapCodec<PotionFlaskTintSource>> POTION_FLASK = ITEM_TINT_SOURCE_TYPES.register("potion_flask", () -> PotionFlaskTintSource.MAP_CODEC);
}
