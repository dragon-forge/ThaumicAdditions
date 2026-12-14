package dev.zeith.thaumadds.content.recipe.crafting;

import net.minecraft.world.item.crafting.*;

abstract class SpecialCustomRecipeTA
		extends CustomRecipe
{
	final SpecialCraftingRecipe spType;
	
	public SpecialCustomRecipeTA(CraftingBookCategory cat, SpecialCraftingRecipe spType)
	{
		super(cat);
		this.spType = spType;
	}
	
	@Override
	public final RecipeSerializer<?> getSerializer()
	{
		return SpecialCraftingRecipe.SERIALIZER;
	}
	
	SpecialCraftingRecipe specialType()
	{
		return spType;
	}
}