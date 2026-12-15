package dev.zeith.thaumadds.client.color;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;

public class CrystalAspectTint
		implements ItemColor
{
	protected static final int FALLBACK = FastColor.ARGB32.opaque(0xFFFFFF);
	
	@Override
	public int getColor(ItemStack stack, int tintIndex)
	{
		AspectInstance instance = AspectUtil.getCrystalAspect(stack, true);
		if(instance == null) return FALLBACK;
		return FastColor.ARGB32.opaque(instance.aspect().value().color());
	}
}
