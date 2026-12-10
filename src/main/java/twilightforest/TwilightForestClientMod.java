package twilightforest;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import twilightforest.client.init.*;

@Mod(value = TwilightForestMod.ID, dist = Dist.CLIENT)
public final class TwilightForestClientMod {

	public TwilightForestClientMod(IEventBus bus, ModContainer container) {
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

		TFBlockEntityRenderers.BLOCK_ENTITY_RENDERERS.register(bus);
		TFBlockStateModels.BLOCK_STATE_MODEL_TYPES.register(bus);
		TFCustomEnvironmentEffectRenderers.CUSTOM_SKYBOX_RENDERERS.register(bus);
		TFCustomEnvironmentEffectRenderers.CUSTOM_WEATHER_EFFECT_RENDERERS.register(bus);
		TFEntityRenderers.ENTITY_RENDERERS.register(bus);
		TFItemModelProperties.CONDITIONAL_ITEM_MODEL_PROPERTY_TYPES.register(bus);
		TFItemModelProperties.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPES.register(bus);
		TFItemModelProperties.SELECT_ITEM_MODEL_PROPERTY_TYPES.register(bus);
		TFItemModels.ITEM_MODEL_TYPES.register(bus);
		TFItemTintSources.ITEM_TINT_SOURCE_TYPES.register(bus);
		TFMapDecorationRenderers.MAP_DECORATION_RENDERERS.register(bus);
		TFMapDecorationRenderers.VANILLA_MAP_DECORATION_RENDERERS.register(bus);
		TFMenuScreens.MENU_SCREENS.register(bus);
		TFParticleProviders.PARTICLE_PROVIDERS.register(bus);
		TFSpecialModelRenderers.SPECIAL_MODEL_RENDERER_TYPES.register(bus);
	}
}
