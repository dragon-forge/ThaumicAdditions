package dev.zeith.thaumadds.content.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.content.recipe.input.RecipeInputEmpty;
import dev.zeith.thaumadds.init.RecipeTypesTA;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record BlueprintRecipe(ResourceLocation blueprintId, ItemStack result)
		implements Recipe<RecipeInputEmpty>
{
	public static final MapCodec<BlueprintRecipe> CODEC = RecordCodecBuilder.mapCodec(inst ->
			inst.group(
					ResourceLocation.CODEC.fieldOf("blueprint").forGetter(BlueprintRecipe::blueprintId),
					ItemStack.OPTIONAL_CODEC.fieldOf("result").forGetter(BlueprintRecipe::result)
			).apply(inst, BlueprintRecipe::new)
	);
	
	@Override
	public boolean matches(RecipeInputEmpty pInput, Level pLevel)
	{
		return false;
	}
	
	@Override
	public ItemStack assemble(RecipeInputEmpty pInput, HolderLookup.Provider pRegistries)
	{
		return result.copy();
	}
	
	@Override
	public boolean canCraftInDimensions(int pWidth, int pHeight)
	{
		return false;
	}
	
	@Override
	public ItemStack getResultItem(HolderLookup.Provider pRegistries)
	{
		return result.copy();
	}
	
	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return RecipeTypesTA.BLUEPRINT_RECIPE;
	}
	
	@Override
	public RecipeType<?> getType()
	{
		return RecipeTypesTA.BLUEPRINT_RECIPE;
	}
}