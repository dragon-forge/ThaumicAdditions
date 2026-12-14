package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.client.screen.GuiShadowEnchanter;
import dev.zeith.thaumadds.content.container.slot.*;
import dev.zeith.thaumadds.content.tile.TileShadowEnchanter;
import lombok.Getter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.*;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.forge.ContainerAPI;
import org.zeith.hammerlib.api.inv.*;

public class ContainerShadowEnchanter
		extends AbstractContainerMenu
		implements IScreenContainer
{
	public final SimpleInventory inventory;
	
	@Getter
	private final TileShadowEnchanter tile;
	
	public ContainerShadowEnchanter(int id, Inventory playerInv, @NotNull TileShadowEnchanter tile)
	{
		super(ContainerAPI.TILE_CONTAINER, id);
		
		this.tile = tile;
		this.inventory = tile.items;
		
		addSlot(new SlotInputValidating(inventory, 0, 8, 17));
		addSlot(new SlotOutputOnly(inventory, 1, 152, 17));
		
		for(int row = 0; row < 3; ++row)
			for(int col = 0; col < 9; ++col)
				addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
		
		for(int col = 0; col < 9; ++col)
			addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
	}
	
	@Override
	public boolean stillValid(Player player)
	{
		var pos = tile.getBlockPos();
		return !tile.isRemoved() && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 64.0;
	}
	
	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		Slot slot = slots.get(index);
		if(!slot.hasItem()) return ItemStack.EMPTY;
		
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		
		if(index < 2)
		{
			if(!moveItemStackTo(stack, 2, slots.size(), true))
				return ItemStack.EMPTY;
		} else if(!moveItemStackTo(stack, 0, 1, false))
			return ItemStack.EMPTY;
		
		if(stack.isEmpty())
			slot.set(ItemStack.EMPTY);
		else
			slot.setChanged();
		
		return copy;
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public Screen openScreen(Inventory inventory, Component label)
	{
		return new GuiShadowEnchanter(this, inventory, label);
	}
}