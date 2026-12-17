package dev.zeith.thaumadds.util;

import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.*;

public class InventoryHelper
{
	public static IItemHandler scoped(IItemHandler delegate, final int... slotsIn)
	{
		final int[] slots = slotsIn.clone();
		return new IItemHandler()
		{
			@Override
			public int getSlots()
			{
				return slots.length;
			}
			
			@Override
			public ItemStack getStackInSlot(int slot)
			{
				return delegate.getStackInSlot(slots[slot]);
			}
			
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
			{
				return delegate.insertItem(slots[slot], stack, simulate);
			}
			
			@Override
			public ItemStack extractItem(int slot, int amount, boolean simulate)
			{
				return delegate.extractItem(slots[slot], amount, simulate);
			}
			
			@Override
			public int getSlotLimit(int slot)
			{
				return delegate.getSlotLimit(slots[slot]);
			}
			
			@Override
			public boolean isItemValid(int slot, ItemStack stack)
			{
				return delegate.isItemValid(slots[slot], stack);
			}
		};
	}
	
	public static IItemHandler insertOnly(final IItemHandler delegate)
	{
		return new IItemHandler()
		{
			@Override
			public int getSlots()
			{
				return delegate.getSlots();
			}
			
			@Override
			public ItemStack getStackInSlot(int slot)
			{
				return delegate.getStackInSlot(slot);
			}
			
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
			{
				return delegate.insertItem(slot, stack, simulate);
			}
			
			@Override
			public ItemStack extractItem(int slot, int amount, boolean simulate)
			{
				return ItemStack.EMPTY;
			}
			
			@Override
			public int getSlotLimit(int slot)
			{
				return delegate.getSlotLimit(slot);
			}
			
			@Override
			public boolean isItemValid(int slot, ItemStack stack)
			{
				return delegate.isItemValid(slot, stack);
			}
		};
	}
	
	public static IItemHandler extractOnly(final IItemHandler delegate)
	{
		return new IItemHandler()
		{
			@Override
			public int getSlots()
			{
				return delegate.getSlots();
			}
			
			@Override
			public ItemStack getStackInSlot(int slot)
			{
				return delegate.getStackInSlot(slot);
			}
			
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
			{
				return stack;
			}
			
			@Override
			public ItemStack extractItem(int slot, int amount, boolean simulate)
			{
				return delegate.extractItem(slot, amount, simulate);
			}
			
			@Override
			public int getSlotLimit(int slot)
			{
				return delegate.getSlotLimit(slot);
			}
			
			@Override
			public boolean isItemValid(int slot, ItemStack stack)
			{
				return false;
			}
		};
	}
	
	public static IItemHandler hybrid(final IItemHandler delegate, final int[] insertOnlyIn, final int[] extractOnlyIn)
	{
		final IntSet insertOnly = IntSet.of(insertOnlyIn);
		final IntSet extractOnly = IntSet.of(extractOnlyIn);
		
		return new IItemHandler()
		{
			@Override
			public int getSlots()
			{
				return delegate.getSlots();
			}
			
			@Override
			public ItemStack getStackInSlot(int slot)
			{
				return delegate.getStackInSlot(slot);
			}
			
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
			{
				return extractOnly.contains(slot) ? stack : delegate.insertItem(slot, stack, simulate);
			}
			
			@Override
			public ItemStack extractItem(int slot, int amount, boolean simulate)
			{
				return insertOnly.contains(slot) ? ItemStack.EMPTY : delegate.extractItem(slot, amount, simulate);
			}
			
			@Override
			public int getSlotLimit(int slot)
			{
				return delegate.getSlotLimit(slot);
			}
			
			@Override
			public boolean isItemValid(int slot, ItemStack stack)
			{
				return !extractOnly.contains(slot) && delegate.isItemValid(slot, stack);
			}
		};
	}
	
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