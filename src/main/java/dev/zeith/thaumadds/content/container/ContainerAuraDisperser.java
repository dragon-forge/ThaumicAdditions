package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.GuiAuraDisperser;
import dev.zeith.thaumadds.content.container.slot.SlotInputValidating;
import dev.zeith.thaumadds.content.tile.TileAuraDisperser;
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

public class ContainerAuraDisperser
		extends AbstractContainerMenu
		implements IScreenContainer
{
	public final SimpleInventory inventory;
	
	@Getter
	@NotNull
	private final TileAuraDisperser tile;
	
	protected final DataSlot usesSlot = DataSlot.standalone();
	protected final DataSlot cooldownSlot = DataSlot.standalone();
	
	public ContainerAuraDisperser(int windowId, Inventory playerInv, @NotNull TileAuraDisperser tile)
	{
		super(ContainerAPI.TILE_CONTAINER, windowId);
		
		addDataSlot(usesSlot);
		addDataSlot(cooldownSlot);
		
		this.tile = tile;
		this.inventory = tile.inventory;
		
		for(int i = 0; i < inventory.getContainerSize(); ++i)
			addSlot(new SlotInputValidating(inventory, i, 62 + (i % 3) * 18, 12 + i / 3 * 18)
					.setBackground(InventoryMenu.BLOCK_ATLAS, InfoTA.id("slot/salt"))
			);
		
		addPlayerInventory(playerInv);
	}
	
	public int getUses()
	{
		return usesSlot.get();
	}
	
	public int getCooldown()
	{
		return cooldownSlot.get();
	}
	
	@Override
	public void broadcastChanges()
	{
		usesSlot.set(tile.uses);
		cooldownSlot.set(tile.cooldown);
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
		
		// Slots 0-8 are the machine's salt slots; everything after that is the player inventory.
		if(index < 9)
		{
			if(!this.moveItemStackTo(stackInSlot, 9, this.slots.size(), true))
				return ItemStack.EMPTY;
		} else
		{
			// Only salt may be placed into the machine's slots.
			if(!this.moveItemStackTo(stackInSlot, 0, 9, false))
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
		return new GuiAuraDisperser(this, inv, label);
	}
}