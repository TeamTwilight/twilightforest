package twilightforest.datagen.data.world;

import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.level.block.sounds.BlockSoundCollection;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import twilightforest.init.TFBlockSoundSets;
import twilightforest.init.TFSounds;

import java.util.Optional;

public class TFBlockSoundSetGenerator {

	public static void bootstrap(BootstrapContext<BlockSoundSet> context) {
		context.register(
			TFBlockSoundSets.JAR,
			new BlockSoundSet(
				new BlockSoundCollection<>(
					Optional.of(TFSounds.JAR_BREAK),
					Optional.of(TFSounds.JAR_STEP),
					Optional.of(TFSounds.JAR_PLACE),
					Optional.of(TFSounds.JAR_HIT),
					Optional.of(TFSounds.JAR_FALL)
				)
			)
		);
	}
}
