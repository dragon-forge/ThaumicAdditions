package dev.zeith.thaumadds.util;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class InventoryHelper
{
	public static ItemStack pushItemC(Container target, ItemStack stack)
	{
		int size = target.getContainerSize();
		
		int emptySlot = -1;
		boolean hasChanged = false;
		
		// Pass 1: Merge with existing items first:
		for(int i = 0; i < size && !stack.isEmpty(); i++)
		{
			var it = target.getItem(i);
			if(it.isEmpty())
			{
				if(emptySlot == -1) emptySlot = i;
				continue;
			}
			
			int max = stack.getMaxStackSize();
			int count = it.getCount();
			if(count <= max && ItemStack.isSameItemSameComponents(stack, it))
			{
				int transfer = Math.min(max - count, stack.getCount());
				stack.shrink(transfer);
				target.setItem(i, it.copyWithCount(count + transfer));
				hasChanged = true;
			}
		}
		
		// Pass 2: Insert into empty slot, if one exists:
		if(emptySlot != -1 && !stack.isEmpty())
		{
			target.setItem(emptySlot, stack.copy());
			stack.shrink(stack.getCount());
			hasChanged = true;
		}
		
		if(hasChanged)
			target.setChanged();
		
		return stack;
	}
	
	public static ItemStack pushItemH(IItemHandlerModifiable target, ItemStack stack)
	{
		int size = target.getSlots();
		
		int emptySlot = -1;
		boolean hasChanged = false;
		
		// Pass 1: Merge with existing items first:
		for(int i = 0; i < size && !stack.isEmpty(); i++)
		{
			var it = target.getStackInSlot(i);
			if(it.isEmpty())
			{
				if(emptySlot == -1) emptySlot = i;
				continue;
			}
			
			int max = stack.getMaxStackSize();
			int count = it.getCount();
			if(count <= max && ItemStack.isSameItemSameComponents(stack, it))
			{
				int transfer = Math.min(max - count, stack.getCount());
				stack.shrink(transfer);
				target.setStackInSlot(i, it.copyWithCount(count + transfer));
				hasChanged = true;
			}
		}
		
		// Pass 2: Insert into empty slot, if one exists:
		if(emptySlot != -1 && !stack.isEmpty())
		{
			target.setStackInSlot(emptySlot, stack.copy());
			stack.shrink(stack.getCount());
			hasChanged = true;
		}
		
		return stack;
	}
}