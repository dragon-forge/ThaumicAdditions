package dev.zeith.thaumadds.util.world;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.zeith.hammerlib.util.java.DirectStorage;

import java.util.function.Predicate;

public class ItemHandlerWrapper
{
	public static IItemHandlerModifiable oneSlot(DirectStorage<ItemStack> stackAccess, int slotLimit, Predicate<ItemStack> isValid)
	{
		return new IItemHandlerModifiable()
		{
			@Override
			public void setStackInSlot(int slot, ItemStack stack)
			{
				if(slot == 0)
					stackAccess.set(stack);
			}
			
			@Override
			public ItemStack getStackInSlot(int slot)
			{
				return slot == 0 ? stackAccess.get() : ItemStack.EMPTY;
			}
			
			@Override
			public int getSlots()
			{
				return 1;
			}
			
			@Override
			public ItemStack insertItem(int slot, ItemStack stack, boolean simulate)
			{
				if(stack.isEmpty())
					return ItemStack.EMPTY;
				if(!isItemValid(slot, stack))
					return stack;
				
				ItemStack stored = getStackInSlot(slot);
				
				int m;
				if(!stored.isEmpty())
				{
					if(stored.getCount() >= Math.min(stored.getMaxStackSize(), getSlotLimit(slot)))
						return stack;
					
					if(!ItemStack.isSameItemSameComponents(stack, stored))
						return stack;
					
					m = Math.min(stack.getMaxStackSize(), getSlotLimit(slot)) - stored.getCount();
					
					if(stack.getCount() <= m)
					{
						if(!simulate)
						{
							ItemStack copy = stack.copy();
							copy.grow(stored.getCount());
							setStackInSlot(slot, copy);
						}
						
						return ItemStack.EMPTY;
					} else
					{
						// copy the stack to not modify the original one
						stack = stack.copy();
						if(!simulate)
						{
							ItemStack copy = stack.split(m);
							copy.grow(stored.getCount());
							setStackInSlot(slot, copy);
						} else
						{
							stack.shrink(m);
						}
						return stack;
					}
				} else
				{
					m = Math.min(stack.getMaxStackSize(), getSlotLimit(slot));
					if(m < stack.getCount())
					{
						// copy the stack to not modify the original one
						stack = stack.copy();
						if(!simulate)
						{
							setStackInSlot(slot, stack.split(m));
							return stack;
						} else
						{
							stack.shrink(m);
							return stack;
						}
					} else
					{
						if(!simulate)
						{
							setStackInSlot(slot, stack);
						}
						return ItemStack.EMPTY;
					}
				}
			}
			
			@Override
			public ItemStack extractItem(int slot, int amount, boolean simulate)
			{
				if(amount == 0 || slot != 0)
					return ItemStack.EMPTY;
				
				ItemStack stackInSlot = getStackInSlot(slot);
				
				if(stackInSlot.isEmpty())
					return ItemStack.EMPTY;
				
				amount = Math.min(stackInSlot.getCount(), amount);
				
				if(simulate)
				{
					return stackInSlot.copyWithCount(amount);
				} else
				{
					ItemStack stack = stackInSlot.copy();
					var extracted = stack.split(amount);
					setStackInSlot(slot, stack);
					return extracted;
				}
			}
			
			@Override
			public int getSlotLimit(int slot)
			{
				return slotLimit;
			}
			
			@Override
			public boolean isItemValid(int slot, ItemStack stack)
			{
				return slot == 0 && isValid.test(stack);
			}
		};
	}
}