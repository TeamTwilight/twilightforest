package twilightforest.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.TextureTransform;
import org.joml.Matrix4f;
import twilightforest.TwilightForestMod;
import twilightforest.client.renderer.block.RedThreadRenderer;
import twilightforest.client.renderer.entity.LichRenderer;

public class TFRenderTypes {

	public static final RenderType RED_THREAD = RenderType.create(
		TwilightForestMod.prefix("red_thread").toString(),
		RenderSetup.builder(TFRenderPipelines.RED_THREAD)
			.withTexture("Sampler0", RedThreadRenderer.TEXTURE)
			.affectsCrumbling()
			.useLightmap()
			.useOverlay()
			.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
			.withForcedSolidModelPhase()
			.createRenderSetup()
	);

	public static final RenderType PROTECTION_BOX = RenderType.create(
		TwilightForestMod.prefix("protection_box").toString(),
		RenderSetup.builder(TFRenderPipelines.PROTECTION_BOX)
			.setOitPipelines(TFRenderPipelines.OIT_PROTECTION_BOX)
			.withTexture("Sampler0", TwilightForestMod.getModelTexture("protectionbox.png"))
			.setTextureTransform(new ProtectionBoxTextureTransform())
			.sortOnUpload()
			.createRenderSetup()
	);

	public static final RenderType SHADOW_CLONE = RenderType.create(
		TwilightForestMod.prefix("shadow_clone").toString(),
		RenderSetup.builder(TFRenderPipelines.SHADOW_CLONE)
			.setOitPipelines(TFRenderPipelines.OIT_SHADOW_CLONE)
			.withTexture("Sampler0", LichRenderer.TEXTURE)
			.useLightmap()
			.useOverlay()
			.affectsCrumbling()
			.sortOnUpload()
			.setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
			.createRenderSetup()
	);

	public static final class ProtectionBoxTextureTransform extends TextureTransform {
		public ProtectionBoxTextureTransform() {
			super("protection_offset_texturing", () -> {
				float tick = (float) (Minecraft.getInstance().getCameraEntity() != null ? Minecraft.getInstance().getCameraEntity().tickCount : 0) + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
				return new Matrix4f().translation((-tick * 0.06F) % 1.0F, (-tick * 0.035F) % 1.0F, 0.0F).scale(0.5F);
			});
		}
	}
}
