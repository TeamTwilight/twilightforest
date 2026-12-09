package twilightforest.client.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.ItemModel;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.model.item.AnimatedItemModel;
import twilightforest.client.model.item.TravellersGearItemModel;
import twilightforest.client.model.item.TrollsteinnItemModel;

public final class TFItemModels {

	public static final DeferredRegister<MapCodec<? extends ItemModel.Unbaked>> ITEM_MODEL_TYPES = DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends ItemModel.Unbaked>, MapCodec<TravellersGearItemModel.Unbaked>> TRAVELLERS_GEAR = ITEM_MODEL_TYPES.register("travellers_gear", () -> TravellersGearItemModel.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends ItemModel.Unbaked>, MapCodec<TrollsteinnItemModel.Unbaked>> TROLLSTEINN = ITEM_MODEL_TYPES.register("trollsteinn", () -> TrollsteinnItemModel.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends ItemModel.Unbaked>, MapCodec<AnimatedItemModel.Unbaked>> ANIMATED = ITEM_MODEL_TYPES.register("animated_item_model", () -> AnimatedItemModel.Unbaked.MAP_CODEC);
}
