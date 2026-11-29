package twilightforest.asm;

import net.neoforged.neoforgespi.transformation.ClassProcessorProvider;
import twilightforest.asm.transformers.armor.ArmorVisibilityRenderingTransformer;
import twilightforest.asm.transformers.beardifier.InjectCustomTerrainBeardifierDuringCreateNoiseChunkTransformer;
import twilightforest.asm.transformers.block.SlimeBlockMomentumTransformer;
import twilightforest.asm.transformers.block.UnrestrainedFrictionTransformer;
import twilightforest.asm.transformers.carver.CustomWorldCarverTransformer;
import twilightforest.asm.transformers.chunk.ChunkStatusTaskTransformer;
import twilightforest.asm.transformers.cloud.PrecipitationAtTransformer;
import twilightforest.asm.transformers.conquered.StructureStartLoadStaticTransformer;
import twilightforest.asm.transformers.entity.PathFinderUnrestrainedByLeashTransformer;
import twilightforest.asm.transformers.entity.ResetStuckUnrestrainedTransformer;
import twilightforest.asm.transformers.entity.UnrestrainedBlockSpeedAndJumpFactorTransformer;
import twilightforest.asm.transformers.entity.WaterCollisionTransformer;
import twilightforest.asm.transformers.entity.WaterSprintTransformer;
import twilightforest.asm.transformers.entity.WaterWalkTransformer;
import twilightforest.asm.transformers.foliage.FoliageColorResolverTransformer;
import twilightforest.asm.transformers.lead.LeashFenceKnotSurvivesTransformer;
import twilightforest.asm.transformers.map.ResolveNearestNonRandomSpreadMapStructureTransformer;
import twilightforest.asm.transformers.map.UpdateMapsInGogglesTransformer;
import twilightforest.asm.transformers.multipart.SendDirtyEntityDataTransformer;
import twilightforest.asm.transformers.player.ReduceMovementFoodExhaustionTransformer;
import twilightforest.asm.transformers.shroom.ModifySoilDecisionForMushroomBlockSurvivabilityTransformer;
import twilightforest.asm.transformers.snow.KeepGrassSnowyForSnowloggableBlocksTransformer;

public class TFCoreMod implements ClassProcessorProvider {

	@Override
	public void createProcessors(Context context, Collector collector) {
		// armor
		collector.add(new ArmorVisibilityRenderingTransformer());

		// beardifier
		collector.add(new InjectCustomTerrainBeardifierDuringCreateNoiseChunkTransformer());

		// carver
		collector.add(new CustomWorldCarverTransformer());

		//block
		collector.add(new SlimeBlockMomentumTransformer());
		collector.add(new UnrestrainedFrictionTransformer());

		// chunk
		collector.add(new ChunkStatusTaskTransformer());

		// cloud
		collector.add(new PrecipitationAtTransformer());

		// conquered
		collector.add(new StructureStartLoadStaticTransformer());

		// entity
		collector.add(new WaterWalkTransformer());
		collector.add(new WaterCollisionTransformer());
		collector.add(new WaterSprintTransformer());
		collector.add(new PathFinderUnrestrainedByLeashTransformer());
		collector.add(new UnrestrainedBlockSpeedAndJumpFactorTransformer());
		collector.add(new ResetStuckUnrestrainedTransformer());

		// foliage
		collector.add(new FoliageColorResolverTransformer());

		// lead
		collector.add(new LeashFenceKnotSurvivesTransformer());

		// map
		collector.add(new ResolveNearestNonRandomSpreadMapStructureTransformer());
		collector.add(new UpdateMapsInGogglesTransformer());

		// multipart
		collector.add(new SendDirtyEntityDataTransformer());

		// player
		collector.add(new ReduceMovementFoodExhaustionTransformer());

		// shroom
		collector.add(new ModifySoilDecisionForMushroomBlockSurvivabilityTransformer());

		//snow
		collector.add(new KeepGrassSnowyForSnowloggableBlocksTransformer());
	}
}