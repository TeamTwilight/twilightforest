package twilightforest.client.init;

import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.CustomWeatherEffectRenderer;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import twilightforest.TwilightForestMod;
import twilightforest.client.TwilightForestRenderInfo;

public final class TFCustomEnvironmentEffectRenderers {

	public static final DeferredRegister<CustomSkyboxRenderer> CUSTOM_SKYBOX_RENDERERS = DeferredRegister.create(NeoForgeClientRegistries.Keys.CUSTOM_SKYBOX_RENDERER, TwilightForestMod.ID);
	public static final DeferredRegister<CustomWeatherEffectRenderer> CUSTOM_WEATHER_EFFECT_RENDERERS = DeferredRegister.create(NeoForgeClientRegistries.Keys.CUSTOM_WEATHER_EFFECT_RENDERER, TwilightForestMod.ID);

	public static final DeferredHolder<CustomSkyboxRenderer, TwilightForestRenderInfo> TWILIGHT_FOREST_SKYBOX = CUSTOM_SKYBOX_RENDERERS.register("sky", TwilightForestRenderInfo::new);
	public static final DeferredHolder<CustomWeatherEffectRenderer, TwilightForestRenderInfo> TWILIGHT_FOREST_WEATHER = CUSTOM_WEATHER_EFFECT_RENDERERS.register("weather", TwilightForestRenderInfo::new);
}
