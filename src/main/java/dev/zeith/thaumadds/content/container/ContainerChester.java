package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.content.entity.EntityChester;
import dev.zeith.thaumadds.init.ContainerTypesTA;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ContainerChester
		extends AbstractContainerMenu
{
	public static final int PLAYER_SLOTS = 36;
	
	@Nullable
	public final EntityChester chester;
	
	public ContainerChester(int containerId, Inventory playerInv, @Nullable Entity entity)
	{
		super(ContainerTypesTA.CHESTER, containerId);
		
		this.chester = entity instanceof EntityChester ec ? ec : null;
		var inventory = this.chester != null ? this.chester.inventory : new SimpleContainer(EntityChester.INVENTORY_SIZE);
		
		for(int k = 0; k < 3; ++k)
			for(int j = 0; j < 9; ++j)
				addSlot(new Slot(playerInv, j + k * 9 + 9, 8 + j * 18, 110 + k * 18));
		
		for(int i = 0; i < 9; ++i)
			addSlot(new Slot(playerInv, i, 8 + i * 18, 168));
		
		int rows = inventory.getContainerSize() / 9;
		for(int r = 0; r < rows; ++r)
			for(int c = 0; c < 9; ++c)
				addSlot(new Slot(inventory, c + r * 9, 8 + c * 18, 17 + r * 18));
	}
	
	@Override
	public boolean stillValid(Player player)
	{
		return chester != null && !chester.isRemoved() && !chester.isDeadOrDying() && chester.isAddedToLevel() && chester.distanceToSqr(player) <= 64.0;
	}
	
	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		var slot = slots.get(index);
		
		if(!slot.hasItem()) return ItemStack.EMPTY;
		
		var stack = slot.getItem();
		var copy = stack.copy();
		
		boolean moved = index < PLAYER_SLOTS ? moveItemStackTo(stack, PLAYER_SLOTS, slots.size(), false) : moveItemStackTo(stack, 0, PLAYER_SLOTS, true);
		if(!moved) return ItemStack.EMPTY;
		
		if(stack.isEmpty()) slot.set(ItemStack.EMPTY);
		else slot.setChanged();
		
		if(stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
		
		slot.onTake(player, stack);
		return copy;
	}
}