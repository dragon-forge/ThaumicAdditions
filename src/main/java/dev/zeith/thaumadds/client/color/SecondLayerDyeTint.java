package dev.zeith.thaumadds.client.color;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public class SecondLayerDyeTint
		implements ItemColor
{
	protected final int fallbackColor;
	
	public SecondLayerDyeTint(int fallbackColor)
	{
		this.fallbackColor = fallbackColor;
	}
	
	@Override
	public int getColor(ItemStack pStack, int pTintIndex)
	{
		return pTintIndex == 1 ? DyedItemColor.getOrDefault(pStack, fallbackColor) : 0xFFFFFFFF;
	}
}