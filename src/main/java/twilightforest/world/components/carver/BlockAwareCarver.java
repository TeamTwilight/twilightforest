package twilightforest.world.components.carver;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.carver.WorldCarver;

import java.util.Optional;

public interface BlockAwareCarver extends WorldCarver {

	boolean canReplaceBlock(BlockState state);

	Optional<CaveWalls> walls();
}
