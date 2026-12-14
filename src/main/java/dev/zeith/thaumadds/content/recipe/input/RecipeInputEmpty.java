package dev.zeith.thaumadds.content.recipe.input;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public enum RecipeInputEmpty
		implements RecipeInput
{
	INSTANCE;
	
	@Override
	public ItemStack getItem(int pIndex)
	{
		return ItemStack.EMPTY;
	}
	
	@Override
	public int size()
	{
		return 0;
	}
}