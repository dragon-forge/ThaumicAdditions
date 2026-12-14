package dev.zeith.thaumadds.content.recipe.input;

import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.storage.loot.LootParams;

public record EntityRecipeInput(LivingEntity entity, ItemStack tool, LootParams.Builder lootParams)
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