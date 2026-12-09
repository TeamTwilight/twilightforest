package twilightforest.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.dispenser.*;

public final class TFDispenseBehaviorTypes {

	public static final DeferredRegister<MapCodec<? extends DispenseBehavior>> DISPENSE_BEHAVIOR_TYPES = DeferredRegister.create(Registries.DISPENSE_BEHAVIOR_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<CandleDispenseBehavior>> CANDLE = DISPENSE_BEHAVIOR_TYPES.register("candle", () -> CandleDispenseBehavior.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<CrumbleDispenseBehavior>> CRUMBLE_HORN = DISPENSE_BEHAVIOR_TYPES.register("peacock_feather_fan", () -> CrumbleDispenseBehavior.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<FeatherFanDispenseBehavior>> PEACOCK_FEATHER_FAN = DISPENSE_BEHAVIOR_TYPES.register("crumble_horn", () -> FeatherFanDispenseBehavior.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<TransformationDispenseBehavior>> TRANSFORMATION_POWDER = DISPENSE_BEHAVIOR_TYPES.register("transformation_powder", () -> TransformationDispenseBehavior.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<MoonwormDispenseBehavior>> MOONWORM = DISPENSE_BEHAVIOR_TYPES.register("moonworm", () -> MoonwormDispenseBehavior.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends DispenseBehavior>, MapCodec<TwilightScepterDispenseBehavior>> TWILIGHT_SCEPTER = DISPENSE_BEHAVIOR_TYPES.register("twilight_scepter", () -> TwilightScepterDispenseBehavior.MAP_CODEC);
}
