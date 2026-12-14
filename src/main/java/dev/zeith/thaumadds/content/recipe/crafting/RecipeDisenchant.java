package dev.zeith.thaumadds.content.recipe.crafting;

import dev.zeith.thaumadds.content.item.ItemDisenchantingFabric;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.Level;

public class RecipeDisenchant
		extends SpecialCustomRecipeTA
{
	public RecipeDisenchant(CraftingBookCategory cat, SpecialCraftingRecipe spType)
	{
		super(cat, spType);
	}
	
	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return pWidth * pHeight >= 2;
	}
	
	@Override
	public boolean matches(CraftingInput pInput, Level pLevel)
	{
		if(pInput.ingredientCount() != 2)
			return false;
		var res = false;
		
		ItemStack enchantedItem = ItemStack.EMPTY;
		boolean fabric = false;
		
		items:
		for(var stack : pInput.items())
		{
			if(stack.isEmpty()) continue;
			
			if(stack.getItem() instanceof ItemDisenchantingFabric)
			{
				if(fabric) return res;
				fabric = true;
			} else if(EnchantmentHelper.hasTag(stack, EnchantmentTags.CURSE))
			{
				if(!enchantedItem.isEmpty()) return res;
				enchantedItem = stack;
			} else if(stack.is(Items.ENCHANTED_BOOK))
			{
				if(!enchantedItem.isEmpty()) return res;
				var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
				for(Holder<Enchantment> e : stored.keySet())
				{
					if(e.is(EnchantmentTags.CURSE))
					{
						enchantedItem = stack;
						continue items;
					}
				}
			} else return res;
		}
		
		return !enchantedItem.isEmpty() && fabric;
	}
	
	@Override
	public ItemStack assemble(CraftingInput pInput, HolderLookup.Provider pRegistries)
	{
		if(pInput.ingredientCount() != 2)
			return ItemStack.EMPTY;
		var res = ItemStack.EMPTY;
		
		ItemStack enchantedItem = ItemStack.EMPTY;
		boolean fabric = false;
		
		items:
		for(var stack : pInput.items())
		{
			if(stack.isEmpty()) continue;
			
			if(stack.getItem() instanceof ItemDisenchantingFabric)
			{
				if(fabric) return res;
				fabric = true;
			} else if(EnchantmentHelper.hasTag(stack, EnchantmentTags.CURSE))
			{
				if(!enchantedItem.isEmpty()) return res;
				enchantedItem = stack;
			} else if(stack.is(Items.ENCHANTED_BOOK))
			{
				if(!enchantedItem.isEmpty()) return res;
				var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
				for(Holder<Enchantment> e : stored.keySet())
				{
					if(e.is(EnchantmentTags.CURSE))
					{
						enchantedItem = stack;
						continue items;
					}
				}
			} else return res;
		}
		
		if(fabric && !enchantedItem.isEmpty())
			return removeCursesFrom(enchantedItem.copyWithCount(1));
		
		return ItemStack.EMPTY;
	}
	
	private ItemStack removeCursesFrom(ItemStack pItem)
	{
		ItemEnchantments ench = EnchantmentHelper.updateEnchantments(pItem,
				b -> b.removeIf(
						h -> h.is(EnchantmentTags.CURSE)
				)
		);
		
		if(pItem.is(Items.ENCHANTED_BOOK) && ench.isEmpty())
			pItem = pItem.transmuteCopy(Items.BOOK);
		
		// Not really sure if we should punish players like this...
//		int i = 0;
//		for(int j = 0; j < ench.size(); j++) i = AnvilMenu.calculateIncreasedRepairCost(i);
//		pItem.set(DataComponents.REPAIR_COST, i);
		
		return pItem;
	}
}