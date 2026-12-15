package dev.zeith.thaumadds.compat.jei;

import com.leclowndu93150.thaumaturge.compat.jei.ingredient.StringSubtypeInterpreter;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.*;
import mezz.jei.api.*;
import mezz.jei.api.ingredients.subtypes.*;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;

@JeiPlugin
public class TACompatJei
		implements IModPlugin
{
	public static final ResourceLocation ROOT = InfoTA.id("main");
	
	@Override
	public ResourceLocation getPluginUid()
	{
		return ROOT;
	}
	
	@Override
	public void registerItemSubtypes(ISubtypeRegistration registration)
	{
		ISubtypeInterpreter<ItemStack> crystalAspectInterpreter = new StringSubtypeInterpreter(TACompatJei::crystalAspectSubtype);
		ISubtypeInterpreter<ItemStack> essentiaInterpreter = new StringSubtypeInterpreter(TACompatJei::essentiaSubtype);
		ISubtypeInterpreter<ItemStack> chargeInterpreter = new StringSubtypeInterpreter(TACompatJei::chargeSubtype);
		
		registration.registerSubtypeInterpreter(BlocksTA.CRYSTAL_BLOCK.asItem(), crystalAspectInterpreter);
		registration.registerSubtypeInterpreter(ItemsTA.VIS_POD, crystalAspectInterpreter);
		registration.registerSubtypeInterpreter(ItemsTA.SEAL_SYMBOL, crystalAspectInterpreter);
		registration.registerSubtypeInterpreter(ItemsTA.VIS_SEEDS, crystalAspectInterpreter);
		registration.registerSubtypeInterpreter(ItemsTA.VIS_SALT, essentiaInterpreter);
		
		for(Item chargeItem : ItemsTA.CHARGE_ITEMS)
			registration.registerSubtypeInterpreter(chargeItem, chargeInterpreter);
	}
	
	private static String crystalAspectSubtype(ItemStack stack, UidContext context)
	{
		var crystal = stack.get(TTDataComponents.CRYSTAL_ASPECT.get());
		return crystal == null ? "" : crystal.toString();
	}
	
	private static String essentiaSubtype(ItemStack stack, UidContext context)
	{
		var list = stack.get(TTDataComponents.ESSENTIA_CONTENTS.get());
		if(list == null || list.isEmpty()) return "";
		return list.contents().toString();
	}
	
	private static String chargeSubtype(ItemStack stack, UidContext context)
	{
		var ch = stack.get(TTDataComponents.CHARGE.get());
		if(ch == null) return "";
		return ch.toString();
	}
}
