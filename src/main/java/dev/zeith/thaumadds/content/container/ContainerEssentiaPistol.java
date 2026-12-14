package dev.zeith.thaumadds.content.container;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.container.slot.*;
import dev.zeith.thaumadds.content.item.ItemEssentiaPistol;
import dev.zeith.thaumadds.init.ContainerTypesTA;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.zeith.hammerlib.api.inv.SimpleInventory;

public class ContainerEssentiaPistol
		extends AbstractContainerMenu
{
	protected final ItemEssentiaPistol.OpenedPistolInfo openInfo;
	protected final Inventory inventory;
	
	protected final DataSlot visPayload = DataSlot.standalone();
	
	public ContainerEssentiaPistol(int pContainerId, Inventory inventory, ItemEssentiaPistol.OpenedPistolInfo openInfo)
	{
		super(ContainerTypesTA.ESSENTIA_PISTOL, pContainerId);
		this.inventory = inventory;
		this.openInfo = openInfo;
		
		addDataSlot(visPayload);
		
		IItemHandlerModifiable handler;
		if(inventory.player.level().isClientSide())
		{
			var si = new SimpleInventory(1);
			si.isStackValid = (i, stack) -> ItemEssentiaPistol.isValidJar(stack);
			handler = si;
		} else
		{
			handler = openInfo.createHandler(inventory, this::broadcastChanges);
		}
		
		addSlot(new SlotInputValidatingIH(handler, 0, 80, 47)
				.setBackground(InventoryMenu.BLOCK_ATLAS, InfoTA.id("slot/jar"))
		);
		
		addPlayerInventory(inventory);
	}
	
	protected void addPlayerInventory(Inventory playerInv)
	{
		int x;
		for(x = 0; x < 3; ++x)
			for(int y = 0; y < 9; ++y)
				this.addSlot(new Slot(playerInv, y + x * 9 + 9, 8 + y * 18, 84 + x * 18));
		
		for(x = 0; x < 9; ++x)
			this.addSlot(openInfo.inventorySlot() == x ? new SlotDisabled(inventory, x, 8 + x * 18, 142) : new Slot(inventory, x, 8 + x * 18, 142));
	}
	
	@Override
	public void broadcastChanges()
	{
		visPayload.set(openInfo.getVisPayload(inventory));
		super.broadcastChanges();
	}
	
	@Override
	public ItemStack quickMoveStack(Player pPlayer, int pIndex)
	{
		var slot = this.slots.get(pIndex);
		
		if(!slot.hasItem())
			return ItemStack.EMPTY;
		
		var stackInSlot = slot.getItem();
		var copy = stackInSlot.copy();
		
		if(pIndex < 1)
		{
			if(!this.moveItemStackTo(stackInSlot, 1, this.slots.size(), true))
				return ItemStack.EMPTY;
		} else if(!this.moveItemStackTo(stackInSlot, 0, 1, false))
			return ItemStack.EMPTY;
		
		if(stackInSlot.isEmpty())
			slot.set(ItemStack.EMPTY);
		else
			slot.setChanged();
		
		return copy;
	}
	
	@Override
	public boolean clickMenuButton(Player pPlayer, int id)
	{
		if(id >= 1 && id <= 32)
		{
			openInfo.setVisPayload(inventory, id);
			broadcastChanges();
			return true;
		}
		return super.clickMenuButton(pPlayer, id);
	}
	
	@Override
	public boolean stillValid(Player pPlayer)
	{
		return !openInfo.get(inventory).isEmpty();
	}
	
	public int getVisPayload()
	{
		return visPayload.get();
	}
}