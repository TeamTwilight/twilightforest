package twilightforest.util;

import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

// [VanillaCopy] this class contains removed methods from vanilla RenderType
public class RenderTypeUtil {

	private static final Function<Identifier, RenderType> WEATHER = createWeather();

	public static RenderType weather(Identifier texture) {
		return WEATHER.apply(texture);
	}

	private static Function<Identifier, RenderType> createWeather() {
		return Util.memoize(
			texture -> RenderType.create(
				"weather",
				RenderSetup.builder(oitStage -> RenderPipelines.particle(new RenderPipelines.ParticleParameters(ParticleRenderPipelineVariant.WEATHER, oitStage)))
					.withTexture("Sampler0", texture)
					.useLightmap()
					.setOutline(RenderSetup.OutlineProperty.NONE)
					.createRenderSetup()
			)
		);
	}
}
