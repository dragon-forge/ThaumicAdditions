package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.infusion.InfusionRecipe;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.*;

public class InfusionRecipeBuilder
		extends BaseResearchGatedRecipeBuilder<InfusionRecipeBuilder>
{
	protected Ingredient catalyst = Ingredient.EMPTY;
	protected final List<Ingredient> ingredients = new ArrayList<>();
	protected int instability;
	protected AspectList aspects = AspectList.EMPTY;
	
	public InfusionRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public InfusionRecipeBuilder instability(int instability)
	{
		this.instability = instability;
		return this;
	}
	
	public InfusionRecipeBuilder aspect(ResourceKey<IAspect> aspect, int amount)
	{
		aspects = aspects.add(registries.holderOrThrow(aspect), amount);
		return this;
	}
	
	public InfusionRecipeBuilder aspects(AspectList aspects)
	{
		this.aspects = this.aspects.add(aspects);
		return this;
	}
	
	public InfusionRecipeBuilder primals(int amount)
	{
		return aspects(AspectUtil.primals(registries, amount));
	}
	
	public InfusionRecipeBuilder catalyst(Object ingredient)
	{
		this.catalyst = RecipeHelper.fromComponent(ingredient);
		return this;
	}
	
	public InfusionRecipeBuilder add(Object ingredient)
	{
		this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	public InfusionRecipeBuilder addAll(Object... ingredients)
	{
		for(Object ingredient : ingredients) this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	public InfusionRecipeBuilder addAll(Iterable<Object> ingredients)
	{
		for(Object ingredient : ingredients) this.ingredients.add(RecipeHelper.fromComponent(ingredient));
		return this;
	}
	
	@Override
	protected void validate()
	{
		super.validate();
		if(catalyst.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have a defined catalyst!");
		if(ingredients.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have a defined ingredient list!");
		if(aspects.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have any aspects!");
	}
	
	@Override
	public void register()
	{
		validate();
		event.register(getIdentifier(), new InfusionRecipe(
						catalyst,
						ingredients,
						aspects,
						instability,
						result,
						Optional.ofNullable(gate)
				)
		);
	}
}
