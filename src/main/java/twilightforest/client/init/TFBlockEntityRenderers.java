package twilightforest.client.init;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.blockentity.state.SpawnerRenderState;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import twilightforest.TwilightForestMod;
import twilightforest.block.entity.*;
import twilightforest.block.entity.spawner.SinisterSpawnerBlockEntity;
import twilightforest.client.renderer.block.*;
import twilightforest.client.state.block.*;
import twilightforest.init.TFBlockEntities;

public final class TFBlockEntityRenderers {

	public static final DependentDeferredRegister.BlockEntityRenderers BLOCK_ENTITY_RENDERERS = DependentDeferredRegister.createBlockEntityRenderers(TwilightForestMod.ID);

	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<FireflyBlockEntity, FireflyRenderState>> FIREFLY = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.FIREFLY, FireflyRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<CicadaBlockEntity, CicadaRenderState>> CICADA = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.CICADA, CicadaRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<MoonwormBlockEntity, MoonwormRenderState>> MOONWORM = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.MOONWORM, MoonwormRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TrophyBlockEntity, TrophyRenderState>> TROPHY = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.TROPHY, TrophyRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TFChestBlockEntity, ChestRenderState>> TF_CHEST = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.TF_CHEST, TFChestRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<TFTrappedChestBlockEntity, ChestRenderState>> TF_TRAPPED_CHEST = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.TF_TRAPPED_CHEST, TFChestRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<SkullChestBlockEntity, SkullChestRenderState>> SKULL_CHEST = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.SKULL_CHEST, SkullChestRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<KeepsakeCasketBlockEntity, SkullChestRenderState>> KEEPSAKE_CASKET = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.KEEPSAKE_CASKET, KeepsakeCasketRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<SkullCandleBlockEntity, SkullCandleRenderState>> SKULL_CANDLE = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.SKULL_CANDLE, SkullCandleRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<ReactorDebrisBlockEntity, ReactorDebrisRenderState>> REACTOR_DEBRIS = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.REACTOR_DEBRIS, ReactorDebrisRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<RedThreadBlockEntity, RedThreadRenderState>> RED_THREAD = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.RED_THREAD, RedThreadRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<CandelabraBlockEntity, CandelabraRenderState>> CANDELABRA = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.CANDELABRA, CandelabraRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<JarBlockEntity, JarRenderState>> JAR = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.JAR, JarRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<MasonJarBlockEntity, JarRenderState>> MASON_JAR = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.MASON_JAR, JarRenderer.MasonJarRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<OminousCandleBlockEntity, OminousCandleRenderState>> OMINOUS_CANDLE = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.OMINOUS_CANDLE, OminousCandleRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<SinisterSpawnerBlockEntity, SpawnerRenderState>> SINISTER_SPAWNER = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.SINISTER_SPAWNER, SinisterSpawnerRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<BrazierBlockEntity, BrazierRenderState>> BRAZIER = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.BRAZIER, BrazierRenderer::new);
	public static final DeferredHolder<BlockEntityRendererProvider<?, ?>, BlockEntityRendererProvider<DryingRackBlockEntity, DryingRackRenderState>> DRYING_RACK = BLOCK_ENTITY_RENDERERS.registerRenderer(TFBlockEntities.DRYING_RACK, DryingRackRenderer::new);
}
