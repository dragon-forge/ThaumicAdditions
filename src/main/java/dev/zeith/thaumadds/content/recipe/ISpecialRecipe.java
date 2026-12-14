package dev.zeith.thaumadds.content.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

public interface ISpecialRecipe<I extends RecipeInput>
		extends Recipe<I>
{
	@Override
	default ItemStack assemble(I pInput, HolderLookup.Provider pRegistries)
	{
		return ItemStack.EMPTY;
	}
	
	@Override
	default boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return false;
	}
	
	@Override
	default ItemStack getResultItem(HolderLookup.Provider pRegistries)
	{
		return ItemStack.EMPTY;
	}
	
	@Override
	default boolean isSpecial()
	{
		return true;
	}
}