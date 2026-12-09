package twilightforest.client.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.properties.*;

public final class TFItemModelProperties {

	public static final DeferredRegister<MapCodec<? extends ConditionalItemModelProperty>> CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES = DeferredRegister.create(ClientRegistries.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPE, TwilightForestMod.ID);
	public static final DeferredRegister<MapCodec<? extends RangeSelectItemModelProperty>> RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPES = DeferredRegister.create(ClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, TwilightForestMod.ID);
	public static final DeferredRegister<SelectItemModelProperty.Type<?, ?>> SELECT_ITEM_MODEL_PROPERTY_TYPES = DeferredRegister.create(ClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends ConditionalItemModelProperty>, MapCodec<MoonwormQueenPulse>> MOONWORM_QUEEN_PULSE = CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register("moonworm_queen_pulse", () -> MoonwormQueenPulse.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends ConditionalItemModelProperty>, MapCodec<OreMeterFlash>> ORE_METER_FLASH = CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register("ore_meter_flash", () -> OreMeterFlash.MAP_CODEC);

	public static final DeferredHolder<MapCodec<? extends RangeSelectItemModelProperty>, MapCodec<PotionFlaskDosage>> POTION_FLASK_DOSAGE = RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPES.register("potion_flask_dosage", () -> PotionFlaskDosage.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends RangeSelectItemModelProperty>, MapCodec<PotionFlaskDamage>> POTION_FLASK_DAMAGE = RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPES.register("potion_flask_damage", () -> PotionFlaskDamage.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends RangeSelectItemModelProperty>, MapCodec<MoonDialPhaseProperty>> MOON_DIAL_PHASE = RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPES.register("moon_dial_phase", () -> MoonDialPhaseProperty.MAP_CODEC);

	public static final DeferredHolder<SelectItemModelProperty.Type<?, ?>, SelectItemModelProperty.Type<Experiment115Type, String>> EXPERIMENT_115_VARIANT = SELECT_ITEM_MODEL_PROPERTY_TYPES.register("experiment_115_variant", () -> Experiment115Type.TYPE);
}
