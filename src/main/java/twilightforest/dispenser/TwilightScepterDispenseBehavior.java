package twilightforest.dispenser;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import twilightforest.entity.projectile.TwilightWandBolt;
import twilightforest.init.TFSounds;

public class TwilightScepterDispenseBehavior implements DamageableStackDispenseBehavior {

	public static final TwilightScepterDispenseBehavior INSTANCE = new TwilightScepterDispenseBehavior();
	public static final MapCodec<TwilightScepterDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private TwilightScepterDispenseBehavior() {
	}

	@Override
	public Projectile getProjectileEntity(Level level, Position position, ItemStack stack) {
		return new TwilightWandBolt(level, position.x(), position.y(), position.z());
	}

	@Override
	public int getDamageAmount() {
		return 1;
	}

	@Override
	public SoundEvent getFiredSound() {
		return TFSounds.TWILIGHT_SCEPTER_USE.get();
	}

	@Override
	public float getProjectileInaccuracy() {
		return 6.0F;
	}

	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
