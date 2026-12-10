package twilightforest.client.init;

import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.neoforge.client.gui.map.IMapDecorationRenderer;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;
import twilightforest.TwilightForestMod;
import twilightforest.client.renderer.map.ConqueredMapIconRenderer;
import twilightforest.client.renderer.map.MagicMapPlayerIconRenderer;
import twilightforest.init.TFMapDecorations;

public final class TFMapDecorationRenderers {

	public static final DependentDeferredRegister<MapDecorationType, IMapDecorationRenderer> MAP_DECORATION_RENDERERS = DependentDeferredRegister.createDependent(NeoForgeClientRegistries.Keys.MAP_DECORATION_RENDERER, TwilightForestMod.ID);
	public static final DependentDeferredRegister<MapDecorationType, IMapDecorationRenderer> VANILLA_MAP_DECORATION_RENDERERS = DependentDeferredRegister.createDependent(NeoForgeClientRegistries.Keys.MAP_DECORATION_RENDERER, "minecraft");

	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> PLAYER = VANILLA_MAP_DECORATION_RENDERERS.register(MapDecorationTypes.PLAYER, MagicMapPlayerIconRenderer::new);

	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> QUEST_GROVE = MAP_DECORATION_RENDERERS.register(TFMapDecorations.QUEST_GROVE, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> NAGA_COURTYARD = MAP_DECORATION_RENDERERS.register(TFMapDecorations.NAGA_COURTYARD, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> LICH_TOWER = MAP_DECORATION_RENDERERS.register(TFMapDecorations.LICH_TOWER, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> LABYRINTH = MAP_DECORATION_RENDERERS.register(TFMapDecorations.LABYRINTH, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> HYDRA_LAIR = MAP_DECORATION_RENDERERS.register(TFMapDecorations.HYDRA_LAIR, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> KNIGHT_STRONGHOLD = MAP_DECORATION_RENDERERS.register(TFMapDecorations.KNIGHT_STRONGHOLD, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> DARK_TOWER = MAP_DECORATION_RENDERERS.register(TFMapDecorations.DARK_TOWER, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> YETI_LAIR = MAP_DECORATION_RENDERERS.register(TFMapDecorations.YETI_LAIR, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> AURORA_PALACE = MAP_DECORATION_RENDERERS.register(TFMapDecorations.AURORA_PALACE, ConqueredMapIconRenderer::new);
	public static final DeferredHolder<IMapDecorationRenderer, IMapDecorationRenderer> FINAL_CASTLE = MAP_DECORATION_RENDERERS.register(TFMapDecorations.FINAL_CASTLE, ConqueredMapIconRenderer::new);
}
