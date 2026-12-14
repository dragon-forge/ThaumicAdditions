package dev.zeith.thaumadds.content.recipe.crafting;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class RecipeSaltApply
		extends SpecialCustomRecipeTA
{
	public RecipeSaltApply(CraftingBookCategory cat, SpecialCraftingRecipe spType)
	{
		super(cat, spType);
	}
	
	@Override
	public boolean matches(CraftingInput pInput, Level pLevel)
	{
		var salt = SaltInputs.of(pInput, 1);
		if(salt == null || salt.aspects().isEmpty()) return false;
		var aspects = salt.aspects();
		var nonSalts = salt.nonSalts();
		if(nonSalts.size() != 1) return false;
		ItemStack nonSalt = nonSalts.getFirst();
		if(!nonSalt.is(TagsTA.Items.VIS_SALT_TARGETS)) return false;
		var itemSalts = nonSalt.getOrDefault(DataComponentsTA.VIS_SALT, EssentiaList.EMPTY);
		aspects = aspects.add(itemSalts.contents());
		int total = aspects.totalAmount();
		int maxSalt = nonSalt.getOrDefault(DataComponentsTA.VIS_SALT_CAPACITY, ItemVisSalt.MAX_VIS);
		return total <= maxSalt;
	}
	
	@Override
	public ItemStack assemble(CraftingInput pInput, HolderLookup.Provider pRegistries)
	{
		var salt = SaltInputs.of(pInput, 1);
		if(salt == null || salt.aspects().isEmpty()) return ItemStack.EMPTY;
		var aspects = salt.aspects();
		var nonSalts = salt.nonSalts();
		if(nonSalts.size() != 1) return ItemStack.EMPTY;
		ItemStack nonSalt = nonSalts.getFirst();
		var itemSalts = nonSalt.getOrDefault(DataComponentsTA.VIS_SALT, EssentiaList.EMPTY);
		aspects = aspects.add(itemSalts.contents());
		var it = nonSalt.copyWithCount(1);
		it.set(DataComponentsTA.VIS_SALT, new EssentiaList(aspects));
		return it;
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
		return pWidth * pWidth > 1;
	}
}