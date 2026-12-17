package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.client.screen.GuiDarknessGenerator;
import dev.zeith.thaumadds.content.container.slot.*;
import dev.zeith.thaumadds.content.tile.TileDarknessGenerator;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.*;
import org.zeith.hammerlib.api.forge.ContainerAPI;
import org.zeith.hammerlib.api.inv.IScreenContainer;

public class ContainerDarknessGenerator
		extends AbstractContainerMenu
		implements IScreenContainer
{
	public final TileDarknessGenerator tile;
	public final int[] data = new int[3];
	
	public ContainerDarknessGenerator(int pContainerId, Inventory playerInv, TileDarknessGenerator tile)
	{
		super(ContainerAPI.TILE_CONTAINER, pContainerId);
		this.tile = tile;
		
		data[0] = tile.getLight();
		data[1] = tile.getProgress();
		data[2] = tile.getMoonPhase();
		
		addDataSlot(DataSlot.shared(data, 0));
		addDataSlot(DataSlot.shared(data, 1));
		addDataSlot(DataSlot.shared(data, 2));
		
		addSlot(new SlotInputValidating(tile.inventory, 0, 21, 30));
		addSlot(new SlotOutputOnly(tile.inventory, 1, 131, 26));
		
		ContainerHelper.addPlayerInventory(playerInv, 8, 84, this::addSlot);
	}
	
	@Override
	public void broadcastChanges()
	{
		data[0] = tile.getLight();
		data[1] = tile.getProgress();
		data[2] = tile.getMoonPhase();
		super.broadcastChanges();
	}
	
	public int getMoonPhase()
	{
		return data[2];
	}
	
	public int getLight()
	{
		return data[0];
	}
	
	public int getProgress()
	{
		return data[1];
	}
	
	@Override
	public ItemStack quickMoveStack(Player player, int index)
	{
		var slot = this.slots.get(index);
		if(!slot.hasItem())
			return ItemStack.EMPTY;
		
		var stackInSlot = slot.getItem();
		var copy = stackInSlot.copy();
		
		if(index < 2)
		{
			if(!this.moveItemStackTo(stackInSlot, 2, this.slots.size(), true))
				return ItemStack.EMPTY;
		} else
		{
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
	public boolean stillValid(Player player)
	{
		var pos = tile.getBlockPos();
		return !tile.isRemoved() && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < 64.0;
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public Screen openScreen(Inventory inv, Component label)
	{
		return new GuiDarknessGenerator(this, inv, label);
	}
}