package twilightforest.inventory.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;

public class AssemblySlot extends Slot {

	public AssemblySlot(Container assemblyMatrix, int slotNum, int x, int y) {
		super(assemblyMatrix, slotNum, x, y, Section.INPUT);
	}
}
