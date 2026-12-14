package dev.zeith.thaumadds.content.recipe.crafting;

import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.init.ItemsTA;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class RecipeSaltMix
		extends SpecialCustomRecipeTA
{
	public RecipeSaltMix(CraftingBookCategory cat, SpecialCraftingRecipe spType)
	{
		super(cat, spType);
	}
	
	@Override
	public boolean matches(CraftingInput pInput, Level pLevel)
	{
		var salt = SaltInputs.of(pInput, 0);
		int tot;
		return salt != null && salt.saltCount() > 1 && (tot = salt.aspects().totalAmount()) > 1 && tot <= ItemVisSalt.MAX_VIS;
	}
	
	@Override
	public ItemStack assemble(CraftingInput pInput, HolderLookup.Provider pRegistries)
	{
		var salt = SaltInputs.of(pInput, 0);
		int tot;
		return salt != null && salt.saltCount() > 1 && (tot = salt.aspects().totalAmount()) > 1 && tot <= ItemVisSalt.MAX_VIS
		       ? ItemsTA.VIS_SALT.salt(salt.aspects())
		       : ItemStack.EMPTY;
	}
	
	@Override
	public ItemStack getResultItem(HolderLookup.Provider pRegistries)
	{
		return ItemsTA.VIS_SALT.getDefaultInstance();
	}
	
	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return pWidth * pHeight > 1;
	}
}