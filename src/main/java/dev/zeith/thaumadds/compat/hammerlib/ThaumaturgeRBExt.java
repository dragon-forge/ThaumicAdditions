package dev.zeith.thaumadds.compat.hammerlib;

import dev.zeith.thaumadds.compat.hammerlib.recipe.*;
import org.zeith.hammerlib.api.recipes.RecipeBuilderExtension;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

@RecipeBuilderExtension.RegisterExt
public class ThaumaturgeRBExt
		extends RecipeBuilderExtension
{
	/**
	 * Constructor for creating a new instance of a recipe builder extension.
	 *
	 * @param event
	 * 		The event object used for registering recipe.
	 */
	public ThaumaturgeRBExt(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public InfusionRecipeBuilder infusion()
	{
		return new InfusionRecipeBuilder(event);
	}
	
	public CrucibleRecipeBuilder crucible()
	{
		return new CrucibleRecipeBuilder(event);
	}
	
	public ShapedArcaneRecipeBuilder shapedArcane()
	{
		return new ShapedArcaneRecipeBuilder(event);
	}
	
	public ShapelessArcaneRecipeBuilder shapelessArcane()
	{
		return new ShapelessArcaneRecipeBuilder(event);
	}
	
	public FluxConcentratorRecipeBuilder fluxConcentrator()
	{
		return new FluxConcentratorRecipeBuilder(event);
	}
	
	public BeheadingRecipeBuilder beheading()
	{
		return new BeheadingRecipeBuilder(event);
	}
	
	public GroupedRecipeBuilder grouped()
	{
		return new GroupedRecipeBuilder(event);
	}
}