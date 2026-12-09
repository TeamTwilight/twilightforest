package twilightforest.client.init;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.renderer.special.*;

public final class TFSpecialModelRenderers {

	public static final DeferredRegister<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>> SPECIAL_MODEL_RENDERER_TYPES = DeferredRegister.create(ClientRegistries.SPECIAL_MODEL_RENDERER_TYPE, TwilightForestMod.ID);

	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<CandelabraSpecialRenderer.Unbaked>> CANDELABRA = SPECIAL_MODEL_RENDERER_TYPES.register("candelabra", () -> CandelabraSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<CicadaSpecialRenderer.Unbaked>> CICADA = SPECIAL_MODEL_RENDERER_TYPES.register("cicada", () -> CicadaSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<FireflySpecialRenderer.Unbaked>> FIREFLY = SPECIAL_MODEL_RENDERER_TYPES.register("firefly", () -> FireflySpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<KeepsakeCasketSpecialRenderer.Unbaked>> KEEPSAKE_CASKET = SPECIAL_MODEL_RENDERER_TYPES.register("keepsake_casket", () -> KeepsakeCasketSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<KnightmetalShieldSpecialRenderer.Unbaked>> KNIGHTMETAL_SHIELD = SPECIAL_MODEL_RENDERER_TYPES.register("knightmetal_shield", () -> KnightmetalShieldSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<MasonJarSpecialRenderer.Unbaked>> MASON_JAR = SPECIAL_MODEL_RENDERER_TYPES.register("mason_jar", () -> MasonJarSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<MoonwormSpecialRenderer.Unbaked>> MOONWORM = SPECIAL_MODEL_RENDERER_TYPES.register("moonworm", () -> MoonwormSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<MysticCrownSpecialRenderer.Unbaked>> MYSTIC_CROWN = SPECIAL_MODEL_RENDERER_TYPES.register("mystic_crown", () -> MysticCrownSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<SkullCandleSpecialRenderer.Unbaked>> SKULL_CANDLE = SPECIAL_MODEL_RENDERER_TYPES.register("skull_candle", () ->  SkullCandleSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<SkullChestSpecialRenderer.Unbaked>> SKULL_CHEST = SPECIAL_MODEL_RENDERER_TYPES.register("skull_chest", () -> SkullChestSpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<TrophySpecialRenderer.Unbaked>> TROPHY = SPECIAL_MODEL_RENDERER_TYPES.register("trophy", () -> TrophySpecialRenderer.Unbaked.MAP_CODEC);
	public static final DeferredHolder<MapCodec<? extends SpecialModelRenderer.Unbaked<?>>, MapCodec<BrazierSpecialRenderer.Unbaked>> BRAZIER = SPECIAL_MODEL_RENDERER_TYPES.register("brazier", () -> BrazierSpecialRenderer.Unbaked.MAP_CODEC);
}
