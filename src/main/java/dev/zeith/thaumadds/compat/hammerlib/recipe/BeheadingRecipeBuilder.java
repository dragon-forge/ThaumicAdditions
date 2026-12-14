package dev.zeith.thaumadds.compat.hammerlib.recipe;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.recipe.BeheadingRecipe;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.neoforged.fml.ModLoadingContext;
import org.zeith.hammerlib.core.adapter.recipe.RecipeBuilder;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;

public class BeheadingRecipeBuilder
		extends RecipeBuilder<BeheadingRecipeBuilder, Recipe<?>>
{
	protected final RegisterRecipesEvent event;
	
	protected EntityTypePredicate entity;
	protected List<LootItemFunction> outputFunctions = new ArrayList<>();
	
	public BeheadingRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
		this.event = event;
	}
	
	public BeheadingRecipeBuilder input(EntityTypePredicate ent)
	{
		this.entity = ent;
		return this;
	}
	
	public BeheadingRecipeBuilder resultFunctions(LootItemFunction... functions)
	{
		this.outputFunctions.addAll(Arrays.asList(functions));
		return this;
	}
	
	protected ResourceLocation transformRecipeIdToContext(ResourceLocation loc)
	{
		var contextModId = ModLoadingContext.get().getActiveNamespace();
		if(loc.getNamespace().equals(contextModId))
			return loc;
		return Resources.location(contextModId, loc.getNamespace() + "/" + loc.getPath());
	}
	
	public ResourceLocation nextId(Item item)
	{
		if(item == null || item == Items.AIR) return null;
		
		ResourceLocation rl = transformRecipeIdToContext(BuiltInRegistries.ITEM.getKey(item));
		rl = InfoTA.id("beheading/" + rl.getNamespace() + "/" + rl.getPath());
		
		if(!event.isRecipeIdTaken(rl)) return rl;
		
		int lastIdx = 1;
		while(true)
		{
			rl = InfoTA.id("beheading/" + rl.getNamespace() + "/" + rl.getPath() + "_" + (lastIdx++));
			var tf = transformRecipeIdToContext(rl);
			if(!event.isRecipeIdTaken(tf)) return tf;
		}
	}
	
	@Override
	public ResourceLocation getIdentifier()
	{
		if(this.identifier != null) return this.identifier;
		return this.identifier = nextId(result.getItem());
	}
	
	@Override
	protected void validate()
	{
		super.validate();
		if(entity == null)
			throw new IllegalStateException(getClass().getSimpleName() + " does not have a defined entity input!");
	}
	
	@Override
	public void register()
	{
		validate();
		event.register(getIdentifier(), new BeheadingRecipe(
						entity,
						result,
						outputFunctions
				)
		);
	}
}
