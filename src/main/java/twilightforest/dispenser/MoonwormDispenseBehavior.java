package twilightforest.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import twilightforest.entity.projectile.MoonwormShot;
import twilightforest.init.TFSounds;

public class MoonwormDispenseBehavior implements DamageableStackDispenseBehavior{

	public static final MoonwormDispenseBehavior INSTANCE = new MoonwormDispenseBehavior();
	public static final MapCodec<MoonwormDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private MoonwormDispenseBehavior() {
	}

	@Override
	public Projectile getProjectileEntity(Level level, Position position, ItemStack stack) {
		return new MoonwormShot(level, position.x(), position.y(), position.z());
	}

	@Override
	public int getDamageAmount() {
		return 2;
	}

	@Override
	public SoundEvent getFiredSound() {
		return TFSounds.MOONWORM_SQUISH.get();
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
