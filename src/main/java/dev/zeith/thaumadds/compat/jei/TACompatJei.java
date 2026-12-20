package dev.zeith.thaumadds.compat.jei;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.compat.jei.ingredient.StringSubtypeInterpreter;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.*;
import mezz.jei.api.*;
import mezz.jei.api.ingredients.subtypes.*;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.Holder;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;

import java.util.stream.Collectors;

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
		var crystal = stack.get(TTDataComponents.CRYSTAL_ASPECT);
		return crystal == null ? "" : crystal.aspect().getKey().location().toString();
	}
	
	private static String essentiaSubtype(ItemStack stack, UidContext context)
	{
		var list = stack.get(TTDataComponents.ESSENTIA_CONTENTS);
		if(list == null || list.isEmpty()) return "";
		return list.contents().entries().stream().map(AspectInstance::aspect).map(Holder::getKey).map(ResourceKey::location).map(ResourceLocation::toString).collect(Collectors.joining(","));
	}
	
	private static String chargeSubtype(ItemStack stack, UidContext context)
	{
		var ch = stack.get(TTDataComponents.CHARGE);
		if(ch == null) return "";
		return ch.toString();
	}
}