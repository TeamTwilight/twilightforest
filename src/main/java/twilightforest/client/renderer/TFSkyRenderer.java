package twilightforest.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.context.ContextKey;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import org.joml.*;
import twilightforest.TwilightForestMod;

import java.lang.Math;
import java.util.Optional;
import java.util.OptionalDouble;

public class TFSkyRenderer implements AutoCloseable {

	public static final ContextKey<Boolean> RENDER_DARK_DISC = new ContextKey<>(TwilightForestMod.prefix("render_dark_disc"));
	private final RenderSystem.AutoStorageIndexBuffer starIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
	private final GpuBuffer starBuffer;
	private int starIndexCount;

	public TFSkyRenderer() {
		this.starBuffer = buildStars();
	}

	public static void extractLevelRender(ExtractLevelRenderStateEvent event) {
		event.getRenderState().setRenderData(RENDER_DARK_DISC, shouldDarkenSky(event.getLevel(), event.getDeltaTracker().getGameTimeDeltaTicks()));
	}

	// [VanillaCopy] of the overworld branch from SkyRenderer#render(...) with our own stars and custom height check for the void sky
	public boolean renderSky(LevelRenderState levelRenderState, SkyRenderState skyRenderState, Matrix4fc modelViewMatrix, GpuBufferSlice skyFog) {
		LevelRenderer levelRenderer = Minecraft.getInstance().levelRenderer;
		GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;

		RenderSystem.setShaderFog(skyFog);

		GpuTextureView colorTexture = gameRenderer.mainRenderTarget().getColorTextureView();
		GpuTextureView depthTexture = gameRenderer.mainRenderTarget().getDepthTextureView();

		try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Twilight Forest Sky", colorTexture, Optional.empty(), depthTexture, OptionalDouble.empty())) {
			RenderSystem.bindDefaultUniforms(renderPass);
			PoseStack poseStack = new PoseStack();
			levelRenderer.skyRenderer.renderSkyDisc(renderPass, skyRenderState.skyColor);
			// TF: Use our own method for stars, rotation is taken from SkyRenderer#renderSunMoonAndStars(...)
			poseStack.pushPose();
			poseStack.rotateDegrees(Axis.YP, -90.0F);
			renderStars(renderPass, poseStack);
			poseStack.popPose();
			// TF: Use custom height checks for the void sky as vanilla hardcodes to 63
			if (Boolean.TRUE.equals(levelRenderState.getRenderData(RENDER_DARK_DISC))) {
				levelRenderer.skyRenderer.renderDarkDisc(renderPass);
			}
		}

		return true;
	}

	private static boolean shouldDarkenSky(ClientLevel level, float partialTicks) {
		return Minecraft.getInstance().player.getEyePosition(partialTicks).y - level.getMinY() < 0.0;
	}

	// [VanillaCopy] of SkyRenderer#renderStars(...) that uses our own buffer and star brightness
	private void renderStars(RenderPass renderPass, PoseStack poseStack) {
		Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
		modelViewStack.pushMatrix();
		modelViewStack.mul(poseStack.last().pose());
		GpuBuffer indexBuffer = starIndices.getBuffer(starIndexCount);
		// TF: Stars are always full bright
		GpuBufferSlice dynamicTransforms = RenderSystem.getDynamicUniforms().writeTransform(new Matrix4f(modelViewStack));
		renderPass.pushDebugGroup(() -> "Twilight Forest Stars");
		renderPass.setPipeline(RenderSystem.getCompiledPipeline(RenderPipelines.STARS));
		RenderSystem.bindDefaultUniforms(renderPass);
		renderPass.setUniform("DynamicTransforms", dynamicTransforms);
		renderPass.setVertexBuffer(0, starBuffer.slice());
		renderPass.setIndexBuffer(indexBuffer, starIndices.type());
		renderPass.drawIndexed(starIndexCount, 1, 0, 0, 0);
		renderPass.popDebugGroup();
		modelViewStack.popMatrix();
	}

	// [VanillaCopy] of SkyRenderer.buildStars but with double the number of them
	private GpuBuffer buildStars() {
		RandomSource random = RandomSource.create(10842L);
		GpuBuffer gpuBuffer;

		try (ByteBufferBuilder byteBufferBuilder = ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION.getVertexSize() * 3000 * 4)) {
			BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION);

			// TF - 1500 -> 3000
			for (int i = 0; i < 3000; ++i) {
				float f1 = random.nextFloat() * 2.0F - 1.0F;
				float f2 = random.nextFloat() * 2.0F - 1.0F;
				float f3 = random.nextFloat() * 2.0F - 1.0F;
				float f4 = 0.15F + random.nextFloat() * 0.1F;
				float f5 = Mth.lengthSquared(f1, f2, f3);
				if (!(f5 <= 0.010000001F) && !(f5 >= 1.0F)) {
					Vector3f vector3f = new Vector3f(f1, f2, f3).normalize(100.0F);
					float f6 = (float)(random.nextDouble() * (float) Math.PI * 2.0);
					Matrix3f matrix3f = new Matrix3f().rotateTowards(new Vector3f(vector3f).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-f6);
					bufferBuilder.addVertex(new Vector3f(f4, -f4, 0.0F).mul(matrix3f).add(vector3f));
					bufferBuilder.addVertex(new Vector3f(f4, f4, 0.0F).mul(matrix3f).add(vector3f));
					bufferBuilder.addVertex(new Vector3f(-f4, f4, 0.0F).mul(matrix3f).add(vector3f));
					bufferBuilder.addVertex(new Vector3f(-f4, -f4, 0.0F).mul(matrix3f).add(vector3f));
				}
			}

			try (MeshData mesh = bufferBuilder.buildOrThrow()) {
				this.starIndexCount = mesh.drawState().indexCount();
				gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "TF Stars buffer", 40, mesh.vertexBuffer());
			}
		}

		return gpuBuffer;
	}

	@Override
	public void close() {
		starBuffer.close();
	}
}
