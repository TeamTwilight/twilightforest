package twilightforest.init;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import twilightforest.TwilightForestMod;

import java.util.List;

public final class TFDispenseBehaviors {

	public static final ResourceKey<List<DispenseBehavior>> CANDLE = makeKey("candle");
	public static final ResourceKey<List<DispenseBehavior>> PEACOCK_FEATHER_FAN = makeKey("peacock_feather_fan");
	public static final ResourceKey<List<DispenseBehavior>> CRUMBLE_HORN = makeKey("crumble_horn");
	public static final ResourceKey<List<DispenseBehavior>> TRANSFORMATION_POWDER = makeKey("transformation_powder");
	public static final ResourceKey<List<DispenseBehavior>> MOONWORM = makeKey("moonworm");
	public static final ResourceKey<List<DispenseBehavior>> TWILIGHT_SCEPTER = makeKey("twilight_scepter");

	private static ResourceKey<List<DispenseBehavior>> makeKey(String id) {
		return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, TwilightForestMod.prefix(id));
	}
}
