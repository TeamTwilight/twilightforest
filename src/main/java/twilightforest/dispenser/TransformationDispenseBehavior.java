package twilightforest.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import twilightforest.item.TransformPowderItem;

public class TransformationDispenseBehavior implements DispenseBehavior {

	public static final TransformationDispenseBehavior INSTANCE = new TransformationDispenseBehavior();
	public static final MapCodec<TransformationDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private TransformationDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack stack) {
		Level level = source.level();
		BlockPos blockpos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		boolean fired = false;
		if (!level.isClientSide()) {
			for (LivingEntity livingentity : level.getEntitiesOfClass(LivingEntity.class, new AABB(blockpos), EntitySelector.NO_SPECTATORS)) {
				if (TransformPowderItem.transformEntityIfPossible(livingentity, null, stack, true)) {
					fired = true;
				}
			}
		}
		return fired ? DispenseResult.success(stack) : DispenseResult.stoppingFailure();
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
