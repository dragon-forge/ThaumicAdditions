package dev.zeith.thaumadds.api.item;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * An item that can store essentia and can request a specific aspect for charging.
 */
public interface IAspectChargableItem
{
	/**
	 * Returns all aspects found in given stack.
	 */
	AspectList getHeldAspects(ItemStack stack, HolderLookup.Provider registryAccess);
	
	/**
	 * Returns if this item can accept given type of essentia
	 */
	boolean canAcceptAspect(ItemStack stack, Holder<IAspect> aspect, HolderLookup.Provider registryAccess);
	
	/**
	 * Returns the maximal amount of given type essentia that can be stored in
	 * specified stack.
	 */
	int getMaxAspectCount(ItemStack stack, Holder<IAspect> aspect, HolderLookup.Provider registryAccess);
	
	/**
	 * Adds the given aspect with given amount to this stack. Returns the amount
	 * that WAS ACCEPTED.
	 */
	int acceptAspect(ItemStack stack, Holder<IAspect> aspect, int amount, HolderLookup.Provider registryAccess);
	
	/**
	 * Extracts the given aspect with amount from this stack. Returns the amount
	 * that WAS EXTRACTED.
	 */
	int extractAspect(ItemStack stack, Holder<IAspect> aspect, int amount, HolderLookup.Provider registryAccess);
	
	@Nullable
	Holder<IAspect> getCurrentRequest(ItemStack stack, HolderLookup.Provider registryAccess);
}