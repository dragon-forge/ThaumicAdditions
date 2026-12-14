package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.GuiCrystalCrusher;
import dev.zeith.thaumadds.content.container.slot.*;
import dev.zeith.thaumadds.content.tile.TileCrystalCrusher;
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

public class ContainerCrystalCrusher
		extends AbstractContainerMenu
		implements IScreenContainer
{
	public final SimpleInventory inventory;
	
	@Getter
	@NotNull
	private final TileCrystalCrusher tile;
	
	protected final DataSlot progress = DataSlot.standalone();
	
	public ContainerCrystalCrusher(int windowId, Inventory playerInv, @NotNull TileCrystalCrusher tile)
	{
		super(ContainerAPI.TILE_CONTAINER, windowId);
		
		addDataSlot(progress);
		
		this.tile = tile;
		this.inventory = tile.inventory;
		
		addSlot(new SlotInputValidating(inventory, 0, 44, 32)
				.setBackground(InventoryMenu.BLOCK_ATLAS, InfoTA.id("slot/crystal"))
		);
		addSlot(new SlotOutputOnly(inventory, 1, 62 + 54, 32));
		
		addPlayerInventory(playerInv);
	}
	
	public int getProgress()
	{
		return progress.get();
	}
	
	@Override
	public void broadcastChanges()
	{
		progress.set(tile.craftTime);
		super.broadcastChanges();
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
		
		if(index < 2)
		{
			if(!this.moveItemStackTo(stackInSlot, 2, this.slots.size(), true))
				return ItemStack.EMPTY;
		} else
		{
			if(!this.moveItemStackTo(stackInSlot, 0, 2, false))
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
		return new GuiCrystalCrusher(this, inv, label);
	}
}