package twilightforest.asmhooks;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.InFluidPredicate;
import twilightforest.init.TFDataAttachments;
import twilightforest.init.custom.TravellersModifiersManager;
import twilightforest.item.travellers_gear.TravellersGearLogic;

@SuppressWarnings({"JavadocReference", "unused"})
public class EntityHooks {

	/**
	 * {@link twilightforest.asm.transformers.entity.WaterWalkTransformer}<p/>
	 *
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.entity.LivingEntity#canStandOnFluid(FluidState)}
	 */
	public static boolean processWaterWalking(boolean o, LivingEntity livingEntity, FluidState fluidState) {
		if (!fluidState.is(FluidTags.WATER))
			return o;

		if (!TravellersModifiersManager.isModifierActive(livingEntity, TravellersModifiersManager.WATER_WALK_MODIFIER))
			return o;

		boolean isWaterWalking = TravellersGearLogic.isWaterWalking(livingEntity);
		if (livingEntity.getFluidHeight(Fluids.WATER) > 0 && isWaterWalking && livingEntity.level().getGameTime() % 3 == 1)
			TravellersGearLogic.waterWalkingSplashEffect(livingEntity);
		return isWaterWalking;
	}

	/**
	 * {@link twilightforest.asm.transformers.entity.WaterCollisionTransformer}<p/>
	 *
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.entity.LivingEntity#getLiquidCollisionShape()}
	 */
	public static VoxelShape processLiquidCollisionShape(VoxelShape o, LivingEntity livingEntity) {
		if (!TravellersModifiersManager.isModifierActive(livingEntity, TravellersModifiersManager.WATER_WALK_MODIFIER))
			return o;

		return TravellersGearLogic.isWaterWalking(livingEntity) ? TravellersGearLogic.WATER_WALKING_COLLISION_SHAPE : o;
	}

	/**
	 * <p>
	 *     {@link twilightforest.asm.transformers.entity.WaterSprintTransformer}
	 * </p>
	 * <p>
	 *     Injection Point:<br/>
	 *     {@link net.minecraft.client.player.LocalPlayer#shouldStopSwimSprinting()}</br>
	 *     {@link net.minecraft.client.player.LocalPlayer#isSprintingPossible(boolean)}
	 * </p>
	 * <p>
	 *     Targets:</br>
	 *     {@link Entity#isInWater()}</br>
	 *     {@link net.minecraft.world.entity.EntityFluidInteraction#isInFluidMatching(Entity, InFluidPredicate)}</br>
	 *     {@link Entity#isInShallowWater()}
	 * </p>
	 */
	public static boolean unrestrainedSprintingInWater(boolean isInWater, LivingEntity livingEntity) {
		if (!TravellersModifiersManager.isModifierActive(livingEntity, TravellersModifiersManager.UNRESTRAINED_MODIFIER))
			return isInWater;
		return !livingEntity.canStandOnFluid(livingEntity.level().getFluidState(livingEntity.blockPosition())) && isInWater;
	}

	/**
	 * {@link twilightforest.asm.transformers.entity.WaterSprintTransformer}<p/>
	 * <p>
	 * Injection Point:<br/>
	 * {@link net.minecraft.client.player.LocalPlayer#shouldStopSwimSprinting()}
	 * Targets: {@link net.minecraft.world.entity.EntityFluidInteraction#isInFluidMatching(Entity, InFluidPredicate)}
	 */
	public static <E extends Entity> InFluidPredicate<E> unrestrainedSwimPredicate(InFluidPredicate<E> o, LivingEntity livingEntity) {
		return (entity, fluidType, height) -> {
			boolean oResult = o.test(entity, fluidType, height);
			if (fluidType != NeoForgeMod.WATER_TYPE.value())
				return oResult;
			return unrestrainedSprintingInWater(oResult, livingEntity);
		};
	}

	/**
	 * {@link twilightforest.asm.transformers.entity.PathFinderUnrestrainedByLeashTransformer} <p/>
	 *
	 * Injection Point:<br/>
	 * {@link net.minecraft.world.entity.PathfinderMob#shouldStayCloseToLeashHolder()}<br/>
	 * Targets: IRETURN
	 */
	public static boolean overrideStayCloseToHolder(boolean prior, PathfinderMob mob) {
		return prior && !mob.hasData(TFDataAttachments.LEASH_PATHFINDER_OVERRIDE);
	}

	/**
	 * {@link twilightforest.asm.transformers.entity.UnrestrainedBlockSpeedAndJumpFactorTransformer} <p/>
	 *
	 * Injection Points:<br/>
	 * {@link net.minecraft.world.entity.Entity#getBlockJumpFactor()}<br/>
	 * {@link net.minecraft.world.entity.Entity#getBlockSpeedFactor()}<br/>
	 * Targets: FRETURN
	 */
	public static float resetFactorWithUnrestrained(float o, Entity entity) {
		return TravellersModifiersManager.isModifierActive(entity, TravellersModifiersManager.UNRESTRAINED_MODIFIER) ? 1.0F : o;
	}

	/**
	 * {@link twilightforest.asm.transformers.entity.ResetStuckUnrestrainedTransformer} <p/>
	 * <p>
	 * Injection Points:<br/>
	 * {@link net.minecraft.world.entity.Entity#move(MoverType, Vec3)}<br/>
	 */
	public static Entity resetStuckUnrestrained(Entity entity) {
		if (!(entity instanceof LivingEntity living) || living.stuckSpeedMultiplier.lengthSqr() <= 1.0E-7 || !TravellersModifiersManager.isModifierActive(entity, TravellersModifiersManager.UNRESTRAINED_MODIFIER))
			return entity;
		living.stuckSpeedMultiplier = Vec3.ZERO;

		return entity;
	}
}
