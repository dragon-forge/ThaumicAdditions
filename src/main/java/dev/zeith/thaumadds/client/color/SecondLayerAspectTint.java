package dev.zeith.thaumadds.client.color;

import net.minecraft.world.item.ItemStack;

public class SecondLayerAspectTint
		extends CrystalAspectTint
{
	@Override
	public int getColor(ItemStack stack, int tintIndex)
	{
		if(tintIndex != 1) return FALLBACK;
		return super.getColor(stack, tintIndex);
	}
}
