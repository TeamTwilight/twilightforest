package twilightforest.datagen.data.world;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.data.worldgen.BootstrapContext;
import twilightforest.dispenser.*;
import twilightforest.init.TFDispenseBehaviors;

import java.util.List;

public class TFDispenseBehaviorGenerator {

	public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
		context.register(TFDispenseBehaviors.CANDLE, List.of(CandleDispenseBehavior.INSTANCE));
		context.register(TFDispenseBehaviors.PEACOCK_FEATHER_FAN, List.of(FeatherFanDispenseBehavior.INSTANCE));
		context.register(TFDispenseBehaviors.CRUMBLE_HORN, List.of(CrumbleDispenseBehavior.INSTANCE));
		context.register(TFDispenseBehaviors.TRANSFORMATION_POWDER, List.of(TransformationDispenseBehavior.INSTANCE));
		context.register(TFDispenseBehaviors.MOONWORM, List.of(MoonwormDispenseBehavior.INSTANCE));
		context.register(TFDispenseBehaviors.TWILIGHT_SCEPTER, List.of(TwilightScepterDispenseBehavior.INSTANCE));
	}
}
