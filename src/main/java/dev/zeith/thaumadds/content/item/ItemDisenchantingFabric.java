package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.world.item.*;
import org.zeith.hammerlib.api.items.coms.CustomGlintComponent;
import org.zeith.hammerlib.core.init.ComponentTypesHL;

public class ItemDisenchantingFabric
		extends Item
{
	public ItemDisenchantingFabric(Properties pProperties)
	{
		super(pProperties
				.durability(32)
				.component(ComponentTypesHL.CUSTOM_GLINT, CustomGlintComponent.rainbow(5000L))
		);
	}
	
	@Override
	public boolean hasCraftingRemainingItem(ItemStack stack)
	{
		return true;
	}
	
	@Override
	public ItemStack getCraftingRemainingItem(ItemStack itemStack)
	{
		itemStack = itemStack.copy();
		itemStack.setDamageValue(itemStack.getDamageValue() + 1);
		if(itemStack.getDamageValue() >= itemStack.getMaxDamage())
			return TTItems.FABRIC.get().getDefaultInstance();
		return itemStack;
	}
	
	@Override
	public boolean isRepairable(ItemStack stack)
	{
		return true;
	}
	
	@Override
	public boolean isValidRepairItem(ItemStack pStack, ItemStack pRepairCandidate)
	{
		return pRepairCandidate.is(TTItems.FABRIC);
	}
	
	@Override
	public boolean isFoil(ItemStack pStack)
	{
		return true;
	}
}