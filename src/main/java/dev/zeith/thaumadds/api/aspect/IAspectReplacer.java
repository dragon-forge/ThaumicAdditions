package dev.zeith.thaumadds.api.aspect;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public interface IAspectReplacer
{
	default void prepareReplacer(RecipeManager recipes, HolderLookup.Provider registries)
	{
	}
	
	default void modifyBaseAspects(HolderLookup.Provider registries, Map<Item, AspectList> aspectMap)
	{
	}
	
	default @NotNull AspectList replaceAspects(Item item, RecipeManager recipes, HolderLookup.Provider registries, IAspectIndex partial, AspectList list)
	{
		return list;
	}
}