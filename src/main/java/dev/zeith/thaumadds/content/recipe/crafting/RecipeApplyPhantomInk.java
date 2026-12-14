package dev.zeith.thaumadds.content.recipe.crafting;

import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class RecipeApplyPhantomInk
		extends SpecialCustomRecipeTA
{
	public RecipeApplyPhantomInk(CraftingBookCategory cat, SpecialCraftingRecipe type)
	{
		super(cat, type);
	}
	
	@Override
	public boolean matches(CraftingInput pInput, Level pLevel)
	{
		boolean hasOneInk = false;
		boolean hasOneTarget = false;
		
		for(int i = 0, len = pInput.size(); i < len; i++)
		{
			var it = pInput.getItem(i);
			if(it.is(ItemsTA.PHANTOM_INK_PHIAL))
			{
				if(hasOneInk) return false;
				hasOneInk = true;
			} else if(it.is(TagsTA.Items.PHANTOM_INK_TARGETS))
			{
				if(hasOneTarget) return false;
				hasOneTarget = true;
			} else return false;
		}
		
		return hasOneInk && hasOneTarget;
	}
	
	@Override
	public ItemStack assemble(CraftingInput pInput, HolderLookup.Provider pRegistries)
	{
		boolean hasOneInk = false;
		ItemStack target = ItemStack.EMPTY;
		
		for(int i = 0, len = pInput.size(); i < len; i++)
		{
			var it = pInput.getItem(i);
			if(it.is(ItemsTA.PHANTOM_INK_PHIAL))
			{
				if(hasOneInk) return ItemStack.EMPTY;
				hasOneInk = true;
			} else if(it.is(TagsTA.Items.PHANTOM_INK_TARGETS))
			{
				if(!target.isEmpty()) return ItemStack.EMPTY;
				target = it;
			} else return ItemStack.EMPTY;
		}
		
		var copy = target.copyWithCount(1);
		copy.set(DataComponentsTA.PHANTOM, true);
		return copy;
	}
	
	@Override
	public NonNullList<ItemStack> getRemainingItems(CraftingInput pInput)
	{
		// Since we don't change the item, leave no remaining item
		return NonNullList.withSize(pInput.size(), ItemStack.EMPTY);
	}
	
	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return pWidth * pHeight > 1;
	}
}