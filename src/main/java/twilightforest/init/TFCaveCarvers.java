package twilightforest.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.world.components.carver.HighlandCavesCarver;
import twilightforest.world.components.carver.TFCavesCarver;

public class TFCaveCarvers {

	public static final DeferredRegister<MapCodec<? extends WorldCarver>> CARVER_TYPES = DeferredRegister.create(Registries.CARVER_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends WorldCarver>, MapCodec<TFCavesCarver>> TF_CAVES = CARVER_TYPES.register("tf_caves", () -> TFCavesCarver.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends WorldCarver>, MapCodec<HighlandCavesCarver>> HIGHLAND_CAVES = CARVER_TYPES.register("highland_caves", () -> HighlandCavesCarver.MAP_CODEC);

	public static final ResourceKey<WorldCarver> TFCAVES_CONFIGURED = registerKey("tf_caves");
	public static final ResourceKey<WorldCarver> HIGHLANDCAVES_CONFIGURED = registerKey("highland_caves");

	private static ResourceKey<WorldCarver> registerKey(String name) {
		return ResourceKey.create(Registries.CARVER, TwilightForestMod.prefix(name));
	}

}
