package dev.zeith.thaumadds.content.item.base;

import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import dev.zeith.thaumadds.*;
import dev.zeith.thaumadds.api.item.IChargeableItem;
import net.minecraft.world.item.*;
import org.zeith.hammerlib.api.items.*;

import java.util.Set;

public abstract class ItemBaseRechargeable
		extends Item
		implements IChargeableItem, ITabItem
{
	public ItemBaseRechargeable(Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public CreativeModeTab getItemCategory()
	{
		return ThaumicAdditions.MOD_TAB.tab();
	}
	
	@Override
	public boolean shouldAddLastInCategory(CreativeTab tab)
	{
		return false;
	}
	
	@Override
	public void fillItemCategory(CreativeModeTab tab, Set<ItemStack> items)
	{
		if(allowedIn(tab))
		{
			items.add(getDefaultInstance());
			var cap = getDefaultInstance();
			RechargeAccess.addVis(cap, getChargeProfile().capacity());
			items.add(cap);
		}
	}
	
	@Override
	public int getBarWidth(ItemStack pStack)
	{
		return Math.round(13.0F * RechargeAccess.fillFraction(pStack));
	}
	
	@Override
	public boolean isBarVisible(ItemStack pStack)
	{
		return true;
	}
	
	@Override
	public int getBarColor(ItemStack pStack)
	{
		return InfoTA.AURA_COLOR;
	}
}