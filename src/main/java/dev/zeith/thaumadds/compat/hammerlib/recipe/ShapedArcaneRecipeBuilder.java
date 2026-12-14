package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.content.recipe.workbench.*;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.*;

public class ShapedArcaneRecipeBuilder
		extends BaseArcaneRecipeBuilder<ShapedArcaneRecipeBuilder>
{
	protected final Map<Character, Ingredient> dictionary = new HashMap<>();
	protected String[] shape;
	
	public ShapedArcaneRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public ShapedArcaneRecipeBuilder shape(String... shapeKeys)
	{
		this.shape = shapeKeys.clone();
		return this;
	}
	
	public ShapedArcaneRecipeBuilder map(char c, Object ingredient)
	{
		dictionary.put(c, RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	@Override
	public void register()
	{
		validate();
		var pattern = ArcaneShapedRecipePattern.of(dictionary, shape);
		event.register(getIdentifier(), new ArcaneShapedCraftingRecipe(
						group,
						vis,
						Optional.ofNullable(gate),
						aspects,
						pattern,
						result
				)
		);
	}
}
