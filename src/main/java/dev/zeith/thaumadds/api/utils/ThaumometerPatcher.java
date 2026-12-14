package dev.zeith.thaumadds.api.utils;

import com.leclowndu93150.thaumaturge.content.item.ThaumometerItem;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.item.*;
import org.zeith.hammerlib.util.java.Cast;

public class ThaumometerPatcher
{
	public static final ThreadLocal<ItemStack> RENDERED_THAUMOMETER = ThreadLocal.withInitial(Cast.constant(ItemStack.EMPTY));
	
	public static boolean isThaumometer(ItemStack instance, Item pItem, Operation<Boolean> original)
	{
		return TTItems.THAUMOMETER.get() == pItem ? instance.getItem() instanceof ThaumometerItem : original.call(instance, pItem);
	}
	
	public static boolean isThaumometer(ItemStack instance)
	{
		return instance.getItem() instanceof ThaumometerItem;
	}
}