package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.api.recipe.ResearchGate;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.zeith.hammerlib.core.adapter.recipe.RecipeBuilder;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

import java.util.Optional;

public abstract class BaseResearchGatedRecipeBuilder<R extends BaseResearchGatedRecipeBuilder<R>>
		extends RecipeBuilder<R, Recipe<?>>
{
	protected final HolderLookup.Provider registries;
	protected ResearchGate gate;
	
	public BaseResearchGatedRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
		this.registries = event.getRegistries();
	}
	
	public R gated(ResourceLocation research)
	{
		return gated(research, Optional.empty(), false);
	}
	
	public R gated(ResourceLocation research, int stage)
	{
		return gated(research, Optional.of(stage), false);
	}
	
	public R gated(ResourceLocation research, Optional<Integer> stage, boolean negate)
	{
		gate = new ResearchGate(research, stage, negate);
		return (R) this;
	}
}
