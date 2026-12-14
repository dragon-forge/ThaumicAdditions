package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneShapelessCraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.*;

public class ShapelessArcaneRecipeBuilder
		extends BaseArcaneRecipeBuilder<ShapelessArcaneRecipeBuilder>
{
	protected final List<Ingredient> ingredients = new ArrayList<>();
	
	public ShapelessArcaneRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public ShapelessArcaneRecipeBuilder add(Object ingredient)
	{
		this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	public ShapelessArcaneRecipeBuilder addAll(Object... ingredients)
	{
		for(Object ingredient : ingredients) this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	public ShapelessArcaneRecipeBuilder addAll(Iterable<Object> ingredients)
	{
		for(Object ingredient : ingredients) this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	@Override
	protected void validate()
	{
		super.validate();
		if(ingredients.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have a defined ingredient list!");
	}
	
	@Override
	public void register()
	{
		validate();
		event.register(getIdentifier(), new ArcaneShapelessCraftingRecipe(
						group,
						vis,
						Optional.ofNullable(gate),
						aspects,
						result,
						ingredients
				)
		);
	}
}
