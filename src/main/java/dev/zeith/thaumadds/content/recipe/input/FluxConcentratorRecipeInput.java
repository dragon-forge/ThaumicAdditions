package dev.zeith.thaumadds.content.recipe.input;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import org.jetbrains.annotations.NotNull;

public record FluxConcentratorRecipeInput(@NotNull BlockPos pos, @NotNull BlockPos fluxConcentratorPos)
		implements RecipeInput
{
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