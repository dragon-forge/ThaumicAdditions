package dev.zeith.thaumadds.content.recipe;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.content.recipe.input.RecipeInputEmpty;
import dev.zeith.thaumadds.init.RecipeTypesTA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.*;

public record GroupedRecipe(List<ResourceLocation> recipes, boolean scrolling, int scrollIntervalMs)
		implements ISpecialRecipe<RecipeInputEmpty>
{
	public static final MapCodec<GroupedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ResourceLocation.CODEC.listOf().fieldOf("entries").forGetter(GroupedRecipe::recipes),
					Codec.BOOL.optionalFieldOf("scrolling", false).forGetter(GroupedRecipe::scrolling),
					Codec.intRange(50, Integer.MAX_VALUE).optionalFieldOf("scroll_interval", 1000).forGetter(GroupedRecipe::scrollIntervalMs)
			).apply(inst, GroupedRecipe::new)
	);
	
	public List<RecipeHolder<?>> pickRecipes(RecipeManager manager)
	{
		if(recipes.isEmpty()) return List.of();
		if(!scrolling()) return recipes().stream().map(manager::byKey).flatMap(Optional::stream).toList();
		long ms = scrollIntervalMs;
		int i = (int) ((System.currentTimeMillis() / ms) % (long) recipes.size());
		var rh = manager.byKey(recipes.get(i)).orElse(null);
		if(rh == null) return List.of();
		return List.of(rh);
	}
	
	@Override
	public boolean matches(RecipeInputEmpty pInput, Level pLevel)
	{
		return false;
	}
	
	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return RecipeTypesTA.GROUPED;
	}
	
	@Override
	public RecipeType<?> getType()
	{
		return RecipeTypesTA.GROUPED;
	}
}