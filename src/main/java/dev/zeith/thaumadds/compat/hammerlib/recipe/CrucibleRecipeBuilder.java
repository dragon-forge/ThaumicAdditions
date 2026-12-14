package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.Optional;

public class CrucibleRecipeBuilder
		extends BaseResearchGatedRecipeBuilder<CrucibleRecipeBuilder>
{
	protected Ingredient catalyst = Ingredient.EMPTY;
	protected AspectList aspects = AspectList.EMPTY;
	
	public CrucibleRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public CrucibleRecipeBuilder aspect(ResourceKey<IAspect> aspect, int amount)
	{
		aspects = aspects.add(registries.holderOrThrow(aspect), amount);
		return this;
	}
	
	public CrucibleRecipeBuilder aspects(AspectList aspects)
	{
		this.aspects = this.aspects.add(aspects);
		return this;
	}
	
	public CrucibleRecipeBuilder primals(int amount)
	{
		return aspects(AspectUtil.primals(registries, amount));
	}
	
	public CrucibleRecipeBuilder catalyst(Object ingredient)
	{
		this.catalyst = RecipeHelper.fromComponent(ingredient);
		return this;
	}
	
	@Override
	protected void validate()
	{
		super.validate();
		if(catalyst.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have a defined catalyst!");
		if(aspects.isEmpty())
			throw new IllegalStateException(getClass().getSimpleName() + " does not have any aspects!");
	}
	
	@Override
	public void register()
	{
		validate();
		event.register(getIdentifier(), new CrucibleRecipe(
						catalyst,
						aspects,
						result,
						Optional.ofNullable(gate)
				)
		);
	}
}
