package twilightforest.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import twilightforest.TwilightForestMod;

public final class TFBlockSoundSets {

	public static final ResourceKey<BlockSoundSet> JAR = makeKey("jar");

	private static ResourceKey<BlockSoundSet> makeKey(String id) {
		return ResourceKey.create(Registries.BLOCK_SOUND_SET, TwilightForestMod.prefix(id));
	}
}
