package dev.zeith.thaumadds.compat.hammerlib.recipe;

import dev.zeith.thaumadds.content.recipe.GroupedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.zeith.hammerlib.core.adapter.recipe.RecipeBuilder;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.*;

public class GroupedRecipeBuilder
		extends RecipeBuilder<GroupedRecipeBuilder, Recipe<?>>
{
	protected final List<ResourceLocation> recipes = new ArrayList<>();
	protected boolean scrolling = true;
	protected int scrollIntervalMs = 1000;
	
	public GroupedRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public GroupedRecipeBuilder scrolling(boolean scrolling)
	{
		this.scrolling = scrolling;
		return this;
	}
	
	public GroupedRecipeBuilder scrollIntervalMs(int scrollIntervalMs)
	{
		this.scrollIntervalMs = scrollIntervalMs;
		return this;
	}
	
	public GroupedRecipeBuilder recipe(ResourceLocation id)
	{
		recipes.add(id);
		return this;
	}
	
	public GroupedRecipeBuilder recipes(Collection<ResourceLocation> ids)
	{
		recipes.addAll(ids);
		return this;
	}
	
	@Override
	public void register()
	{
		event.register(getIdentifier(), new GroupedRecipe(recipes, scrolling, scrollIntervalMs));
	}
}