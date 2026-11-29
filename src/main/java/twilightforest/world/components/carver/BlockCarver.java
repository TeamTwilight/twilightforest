package twilightforest.world.components.carver;

import net.minecraft.world.level.chunk.CarverOutput;
import org.apache.commons.lang3.mutable.MutableBoolean;

public interface BlockCarver {

	void carve(int x, int y, int z, MutableBoolean isSurface);

	record Marking(CarverOutput output, int minY) implements BlockCarver {

		@Override
		public void carve(int x, int y, int z, MutableBoolean isSurface) {
			if (y >= minY)
				output.carve(x, y, z);
		}
	}
}
