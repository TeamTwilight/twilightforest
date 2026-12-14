package twilightforest.client.renderer;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import twilightforest.TwilightForestMod;

import java.util.Optional;

public class TFRenderPipelines {

	public static final String AURORA_UNIFORM = "TwilightForestAurora";

	private static final BlendFunction SHADOW = new BlendFunction(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);

	public static final RenderPipeline AURORA = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
		.withLocation(TwilightForestMod.prefix("pipeline/aurora"))
		.withVertexShader(TwilightForestMod.prefix("core/aurora/aurora"))
		.withFragmentShader(TwilightForestMod.prefix("core/aurora/aurora"))
		.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
		.withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
		.withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
		.withBindGroupLayout(BindGroupLayout.builder().withUniform(AURORA_UNIFORM, UniformType.UNIFORM_BUFFER).build())
		.build();

	public static final RenderPipeline RED_THREAD = RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
		.withLocation(TwilightForestMod.prefix("core/red_thread/red_thread"))
		.withVertexShader("core/block")
		.withFragmentShader("core/block")
		.withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
		.withVertexBinding(0, DefaultVertexFormat.BLOCK)
		.withPrimitiveTopology(PrimitiveTopology.QUADS)
		.withCull(true)
		.withDepthStencilState(Optional.of(new DepthStencilState(CompareOp.ALWAYS_PASS, false)))
		.withBindGroupLayout(BindGroupLayouts.SAMPLER0_SAMPLER2)
		.build();

	public static RenderPipeline protectionBox(@Nullable OitStage stage) {
		Identifier id = TwilightForestMod.prefix("protection_box");
		return RenderPipelines.dynamicPipeline(
			stage,
			id,
			oitStage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
					.withVertexShader("core/entity")
					.withFragmentShader("core/entity")
					.withShaderDefine("ALPHA_CUTOUT", RenderPipelines.ALPHA_CUTOUT_THRESHOLD_DEFAULT)
					.withShaderDefine("NO_CARDINAL_LIGHTING")
					.withShaderDefine("APPLY_TEXTURE_MATRIX")
					.withCull(false)
					.withVertexBinding(0, DefaultVertexFormat.ENTITY)
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withBindGroupLayout(BindGroupLayouts.SAMPLER0),
				id,
				true,
				oitStage,
				nonOit -> nonOit.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(DepthStencilState.DEFAULT),
				null,
				null,
				colorOutput -> colorOutput.withShaderDefine("NO_OVERLAY").withShaderDefine("EMISSIVE"),
				null
			)
		);
	}

	public static RenderPipeline shadowClone(@Nullable OitStage stage) {
		Identifier id = TwilightForestMod.prefix("shadow_clone");
		return RenderPipelines.dynamicPipeline(
			stage,
			id,
			oitStage -> RenderPipelines.finishDynamicPipeline(
				RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
					.withVertexShader("core/entity")
					.withFragmentShader("core/entity")
					.withShaderDefine("ALPHA_CUTOUT", RenderPipelines.ALPHA_CUTOUT_THRESHOLD_DEFAULT)
					.withCull(false)
					.withVertexBinding(0, DefaultVertexFormat.ENTITY)
					.withPrimitiveTopology(PrimitiveTopology.QUADS)
					.withBindGroupLayout(BindGroupLayouts.SAMPLER0)
					.withBindGroupLayout(BindGroupLayouts.LIGHTING),
				id,
				true,
				oitStage,
				nonOit -> nonOit.withColorTargetState(new ColorTargetState(SHADOW)).withDepthStencilState(DepthStencilState.DEFAULT),
				null,
				null,
				colorOutput -> colorOutput.withBindGroupLayout(BindGroupLayouts.SAMPLER1).withBindGroupLayout(BindGroupLayouts.SAMPLER2),
				null
			)
		);
	}
}
