package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.client.screen.GuiGrowthChamber;
import dev.zeith.thaumadds.content.container.slot.*;
import dev.zeith.thaumadds.content.tile.TileGrowthChamber;
import lombok.Getter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.*;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.forge.ContainerAPI;
import org.zeith.hammerlib.api.inv.*;
import org.zeith.hammerlib.client.screen.MenuWithProgressBars;

import java.util.List;

public class ContainerGrowthChamber
		extends MenuWithProgressBars
		implements IScreenContainer
{
	public final SimpleInventory inventory;
	
	@Getter
	@NotNull
	private final TileGrowthChamber tile;
	
	public ContainerGrowthChamber(int windowId, Inventory playerInv, @NotNull TileGrowthChamber tile)
	{
		super(ContainerAPI.TILE_CONTAINER, windowId,
				ComplexProgressHandler.withProperties(List.of(
								tile.bufferProp,
								tile.drainedVisProp
						), tile.registryAccess()
				)
		);
		
		this.tile = tile;
		this.inventory = tile.growthInventory;
		
		addSlot(new SlotInputValidating(inventory, 0, 21, 30));
		addSlot(new SlotOutputOnly(inventory, 1, 131, 26));
		
		addPlayerInventory(playerInv);
	}
	
	protected void addPlayerInventory(Inventory playerInv)
	{
		int x;
		for(x = 0; x < 3; ++x)
			for(int y = 0; y < 9; ++y)
				this.addSlot(new Slot(playerInv, y + x * 9 + 9, 8 + y * 18, 84 + x * 18));
		
		for(x = 0; x < 9; ++x)
			this.addSlot(new Slot(playerInv, x, 8 + x * 18, 142));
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
		var slot = this.slots.get(index);
		if(!slot.hasItem())
			return ItemStack.EMPTY;
		
		var stackInSlot = slot.getItem();
		var copy = stackInSlot.copy();
		
		// Slots 0 and 1 are the chamber's; everything after that is the player inventory.
		if(index < 2)
		{
			if(!this.moveItemStackTo(stackInSlot, 2, this.slots.size(), true))
				return ItemStack.EMPTY;
		} else
		{
			// Only the seed input slot (0) accepts item from the player inventory.
			if(!this.moveItemStackTo(stackInSlot, 0, 1, false))
				return ItemStack.EMPTY;
		}
		
		if(stackInSlot.isEmpty())
			slot.set(ItemStack.EMPTY);
		else
			slot.setChanged();
		
		return copy;
	}
	
	@Override
	public void removed(Player player)
	{
		super.removed(player);
		
		if(tile != null && !player.isSpectator())
			tile.setChanged();
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public Screen openScreen(Inventory inv, Component label)
	{
		return new GuiGrowthChamber(this, inv, label);
	}
}