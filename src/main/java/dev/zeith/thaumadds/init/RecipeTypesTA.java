package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.content.recipe.crafting.SpecialCraftingRecipe;
import dev.zeith.thaumadds.content.recipe.types.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface RecipeTypesTA
{
	@RegistryName("salt_mix")
	RecipeSerializer<?> DYNAMIC_CRAFTING_RECIPES = SpecialCraftingRecipe.getSerializer();
	
	@RegistryName("flux_concentrator")
	FluxConcentratorRecipeType FLUX_CONCENTRATOR = new FluxConcentratorRecipeType();
	
	@RegistryName("blueprint_recipe")
	BlueprintRecipeType BLUEPRINT_RECIPE = new BlueprintRecipeType();
	
	@RegistryName("beheading")
	BeheadingRecipeType BEHEADING = new BeheadingRecipeType();
	
	@RegistryName("group")
	GroupedRecipeType GROUPED = new GroupedRecipeType();
}