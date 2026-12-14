package dev.zeith.thaumadds.compat.hammerlib.recipe;

import dev.zeith.thaumadds.content.recipe.FluxConcentratorRecipe;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.core.adapter.recipe.RecipeBuilder;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

public class FluxConcentratorRecipeBuilder
		extends RecipeBuilder<FluxConcentratorRecipeBuilder, Recipe<?>>
{
	protected BlockPredicate inputState;
	protected BlockState outputState;
	protected Ingredient inputIngredient = Ingredient.EMPTY;
	protected boolean copyProperties = true;
	
	public FluxConcentratorRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public FluxConcentratorRecipeBuilder input(BlockPredicate inputState, Object inputIngredient)
	{
		this.inputState = inputState;
		this.inputIngredient = RecipeHelper.fromComponent(inputIngredient);
		return this;
	}
	
	public FluxConcentratorRecipeBuilder output(BlockState outputState)
	{
		this.outputState = outputState;
		return this;
	}
	
	public FluxConcentratorRecipeBuilder copyProperties(boolean copyProperties)
	{
		this.copyProperties = copyProperties;
		return this;
	}
	
	@Override
	protected void validate()
	{
		if(inputState == null)
			throw new IllegalStateException(getClass().getSimpleName() + " does not have an input BlockState!");
		if(outputState == null)
			throw new IllegalStateException(getClass().getSimpleName() + " does not have an output BlockState!");
	}
	
	@Override
	public void register()
	{
		validate();
		event.register(getIdentifier(), new FluxConcentratorRecipe(
						inputState,
						outputState,
						inputIngredient,
						result,
						copyProperties
				)
		);
	}
}
