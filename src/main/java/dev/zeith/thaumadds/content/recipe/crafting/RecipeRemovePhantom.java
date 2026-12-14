package dev.zeith.thaumadds.content.recipe.crafting;

import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class RecipeRemovePhantom
		extends SpecialCustomRecipeTA
{
	public RecipeRemovePhantom(CraftingBookCategory cat, SpecialCraftingRecipe type)
	{
		super(cat, type);
	}
	
	private static boolean isWaterBucket(ItemStack stack)
	{
		return stack.is(Items.WATER_BUCKET);
	}
	
	private static boolean isPhantom(ItemStack stack)
	{
		return !stack.isEmpty() && stack.getOrDefault(DataComponentsTA.PHANTOM, false);
	}
	
	@Override
	public boolean matches(CraftingInput pInput, Level pLevel)
	{
		boolean hasOneInk = false;
		boolean hasOneBucket = false;
		
		for(int i = 0, len = pInput.size(); i < len; i++)
		{
			var it = pInput.getItem(i);
			if(isPhantom(it))
			{
				if(hasOneInk) return false;
				hasOneInk = true;
			} else if(isWaterBucket(it))
			{
				if(hasOneBucket) return false;
				hasOneBucket = true;
			} else return false;
		}
		
		return hasOneInk && hasOneBucket;
	}
	
	@Override
	public ItemStack assemble(CraftingInput pInput, HolderLookup.Provider pRegistries)
	{
		ItemStack target = ItemStack.EMPTY;
		
		for(int i = 0, len = pInput.size(); i < len; i++)
		{
			var it = pInput.getItem(i);
			if(isPhantom(it))
			{
				if(!target.isEmpty()) return ItemStack.EMPTY;
				target = it.copyWithCount(1);
			} else if(!isWaterBucket(it)) return ItemStack.EMPTY;
		}
		
		if(target.isEmpty()) return ItemStack.EMPTY;
		
		target.remove(DataComponentsTA.PHANTOM);
		return target;
	}
	
	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput pInput)
	{
		var remaining = NonNullList.withSize(pInput.size(), ItemStack.EMPTY);
		
		for(int i = 0, len = pInput.size(); i < len; i++)
		{
			if(isWaterBucket(pInput.getItem(i)))
				remaining.set(i, new ItemStack(Items.BUCKET));
		}
		
		return remaining;
	}
	
	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return pWidth * pHeight > 1;
	}
}