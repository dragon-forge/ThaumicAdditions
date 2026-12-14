package dev.zeith.thaumadds.content.container;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.taint.item.*;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import dev.zeith.thaumadds.content.container.slot.SlotDisabled;
import dev.zeith.thaumadds.content.item.ItemCrystalBag;
import dev.zeith.thaumadds.init.ContainerTypesTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

public class ContainerCrystalBag
		extends AbstractContainerMenu
{
	protected final Inventory inventory;
	protected final ItemCrystalBag.OpenedBagInfo crystalBagSlot;
	
	public ContainerCrystalBag(int pContainerId, Inventory inventory, ItemCrystalBag.OpenedBagInfo crystalBagSlot)
	{
		super(ContainerTypesTA.CRYSTAL_BAG, pContainerId);
		this.inventory = inventory;
		this.crystalBagSlot = crystalBagSlot;
		
		int x;
		for(x = 0; x < 3; ++x)
			for(int y = 0; y < 9; ++y)
				this.addSlot(new Slot(inventory, y + x * 9 + 9, 8 + y * 18, 84 + x * 18));
		
		for(x = 0; x < 9; ++x)
			this.addSlot(crystalBagSlot.inventorySlot() == x ? new SlotDisabled(inventory, x, 8 + x * 18, 142) : new Slot(inventory, x, 8 + x * 18, 142));
	}
	
	public AspectList getAspects()
	{
		return crystalBagSlot.bag().getStoredAspects(getCrystalBag());
	}
	
	public ItemStack getCrystalBag()
	{
		return crystalBagSlot.get(inventory);
	}
	
	@Override
	public ItemStack quickMoveStack(Player pPlayer, int pIndex)
	{
		var slot = slots.get(pIndex);
		ItemStack slotStack;
		if(slot.hasItem() && (slotStack = slot.getItem()).is(TTItems.ESSENTIA_CRYSTAL))
		{
			var bag = crystalBagSlot.bag();
			var al = ItemEssentiaCrystal.aspectOf(slotStack);
			if(al != null)
			{
				slotStack = slotStack.copy();
				slotStack.shrink(bag.insertAspect(getCrystalBag(), al, slotStack.getCount(), false));
				slot.set(slotStack);
			}
		}
		return ItemStack.EMPTY;
	}
	
	@Override
	public boolean stillValid(Player pPlayer)
	{
		return !getCrystalBag().isEmpty();
	}
	
	public void onAspectClick(ServerPlayer player, ResourceKey<IAspect> aspectKey, boolean shift, int btn)
	{
		ItemStack mouse = getCarried().copy();
		
		var bagItem = crystalBagSlot.bag();
		
		if(aspectKey != null)
		{
			var aspect = player.registryAccess().holderOrThrow(aspectKey);
			
			if(mouse.isEmpty())
			{
				int reduce = shift && btn == 1 ? 1 : 64;
				if(btn == 1) reduce = Mth.ceil(reduce / 2.0F);
				reduce = bagItem.extractAspect(getCrystalBag(), aspect, reduce, false);
				
				setCarried(EssentiaCrystalFactory.of(aspect, reduce));
			} else if(mouse.getItem() instanceof ItemEssentiaCrystal)
			{
				var heldAspect = ItemEssentiaCrystal.aspectOf(mouse);
				
				if(btn == 0)
				{
					int accept = bagItem.insertAspect(getCrystalBag(), heldAspect, shift ? 1 : mouse.getCount(), false);
					mouse.shrink(accept);
					setCarried(mouse);
				} else if(btn == 1 && AspectUtil.same(aspect, heldAspect))
				{
					int accept = bagItem.extractAspect(getCrystalBag(), aspect, mouse.getMaxStackSize() - Math.max(mouse.getCount(), shift ? 63 : 0), false);
					mouse.grow(accept);
					setCarried(mouse);
				}
			}
			return;
		}
		
		if(!mouse.isEmpty() && mouse.getItem() instanceof ItemEssentiaCrystal)
		{
			var heldAspect = ItemEssentiaCrystal.aspectOf(mouse);
			if(btn == 0)
			{
				mouse.shrink(bagItem.insertAspect(getCrystalBag(), heldAspect, shift ? 1 : mouse.getCount(), false));
				setCarried(mouse);
			}
		}
	}
}