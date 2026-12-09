package twilightforest.dispenser;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import twilightforest.util.TFItemStackUtils;

//[VanillaCopy] of ProjectileDispenseBehavior, but it damages the stack instead of using it up every shot
public interface DamageableStackDispenseBehavior extends DispenseBehavior {

	@Override
	default DispenseResult execute(BlockSource source, ItemStack stack) {
		ServerLevel level = source.level();
		Position pos = DispenserBlock.getDispensePosition(source);
		Direction direction = source.state().getValue(DispenserBlock.FACING);
		if (stack.getMaxDamage() < stack.getDamageValue() + this.getDamageAmount())
			return DispenseResult.stoppingFailure();

		Projectile projectileentity = this.getProjectileEntity(level, pos, stack);
		projectileentity.shoot(direction.getStepX(), (float) direction.getStepY() + 0.1F, direction.getStepZ(), this.getProjectileVelocity(), this.getProjectileInaccuracy());
		level.addFreshEntity(projectileentity);
		TFItemStackUtils.hurtButDontBreak(stack, 1, level, null);

		return DispenseResult.success(stack);
	}

	@Override
	default void playSuccessSound(BlockSource source) {
		source.level().playSound(null, source.center().x(), source.center().y(), source.center().z(), this.getFiredSound(), SoundSource.NEUTRAL, 1.0F, 1.0F);
	}

	//bigger inaccuracy is a good thing in this case, right?
	default float getProjectileInaccuracy() {
		return 18.0F;
	}

	default float getProjectileVelocity() {
		return 1.1F;
	}

	Projectile getProjectileEntity(Level level, Position position, ItemStack stack);

	int getDamageAmount();

	SoundEvent getFiredSound();
}
