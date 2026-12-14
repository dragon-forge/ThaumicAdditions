package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.api.items.*;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import dev.zeith.thaumadds.content.item.base.ItemBaseRechargeable;
import net.minecraft.world.item.ItemStack;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemVisScribingTools
		extends ItemBaseRechargeable
{
	public static final int MAX_USES = 150;
	public static final int RATIO = 3;
	
	public ItemVisScribingTools(Properties pProperties)
	{
		super(pProperties.stacksTo(1));
		TagAdapter.bind(TTItemTags.SCRIBING_TOOLS, this);
	}
	
	@Override
	public ChargeProfile getChargeProfile()
	{
		return new ChargeProfile(ItemVisScribingTools.MAX_USES * ItemVisScribingTools.RATIO, ChargeDisplay.ON_CHANGE);
	}
	
	@Override
	public int getDamage(ItemStack stack)
	{
		return MAX_USES - RechargeAccess.storedVis(stack) / RATIO;
	}
	
	@Override
	public int getMaxDamage(ItemStack stack)
	{
		return RechargeAccess.storedVis(stack) > RATIO ? MAX_USES : 0;
	}
	
	@Override
	public void setDamage(ItemStack stack, int damage)
	{
		int damageTaken = damage - getDamage(stack);
		RechargeAccess.spendVis(stack, damageTaken * RATIO);
	}
}