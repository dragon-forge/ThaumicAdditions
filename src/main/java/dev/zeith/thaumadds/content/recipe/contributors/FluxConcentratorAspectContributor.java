package dev.zeith.thaumadds.content.recipe.contributors;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.content.recipe.FluxConcentratorRecipe;
import dev.zeith.thaumadds.init.RecipeTypesTA;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

import java.util.*;

public class FluxConcentratorAspectContributor
		implements IAspectRecipeContributor
{
	private Map<Item, List<Candidate>> candidates = Map.of();
	
	private record Candidate(Ingredient input, int count) {}
	
	@Override
	public void beginBuild(RecipeManager recipes, HolderLookup.Provider registries)
	{
		Map<Item, List<Candidate>> map = new HashMap<>();
		int skipped = 0;
		for(RecipeHolder<FluxConcentratorRecipe> holder : recipes.getAllRecipesFor(RecipeTypesTA.FLUX_CONCENTRATOR))
		{
			var conc = holder.value();
			try
			{
				var output = conc.getOutputItem();
				
				if(output != null && !output.isEmpty() && !conc.getIngredients().isEmpty())
				{
					map.computeIfAbsent(output.getItem(), item -> new ArrayList<>())
					   .add(new Candidate(conc.getIngredients().getFirst(), Math.max(1, output.getCount())));
				}
			} catch(RuntimeException e)
			{
				skipped++;
			}
		}
		if(skipped > 0)
		{
			ThaumicAdditions.log.warn("Skipped {} flux concentrator recipes with unreadable results while indexing aspects", skipped);
		}
		candidates = map;
	}
	
	@Override
	public Optional<AspectList> derive(Item item, RecipeManager recipes, HolderLookup.Provider registries, IAspectIndex partial)
	{
		List<Candidate> list = candidates.get(item);
		if(list == null)
			return Optional.empty();
		AspectList best = null;
		int bestSize = Integer.MAX_VALUE;
		for(Candidate candidate : list)
		{
			var input = representativeStack(candidate.input());
			if(input.isEmpty() || input.is(item))
				continue;
			AspectList out = AspectList.EMPTY;
			for(AspectInstance entry : partial.of(input).entries())
			{
				int amount = entry.amount() / candidate.count();
				if(amount > 0)
				{
					out = out.add(entry.aspect(), amount);
				}
			}
			int size = out.totalAmount();
			if(size > 0 && size < bestSize)
			{
				best = out;
				bestSize = size;
			}
		}
		if(best != null)
			best = best.add(registries.holderOrThrow(TTAspects.VITIUM), 5);
		return Optional.ofNullable(best);
	}
	
	static ItemStack representativeStack(Ingredient ingredient)
	{
		return Arrays.stream(ingredient.getItems())
		             .findFirst()
		             .map(found -> found.copyWithCount(1))
		             .orElse(ItemStack.EMPTY);
	}
}
