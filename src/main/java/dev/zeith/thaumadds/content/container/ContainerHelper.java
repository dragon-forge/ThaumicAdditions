package dev.zeith.thaumadds.content.container;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.function.Consumer;

public class ContainerHelper
{
	public static void addPlayerInventory(Inventory inventory, int baseX, int baseY, Consumer<Slot> addSlot)
	{
		int x;
		for(x = 0; x < 3; ++x)
			for(int y = 0; y < 9; ++y)
				addSlot.accept(new Slot(inventory, y + x * 9 + 9, baseX + y * 18, baseY + x * 18));
		
		for(x = 0; x < 9; ++x)
			addSlot.accept(new Slot(inventory, x, baseX + x * 18, baseY + 58));
	}
}