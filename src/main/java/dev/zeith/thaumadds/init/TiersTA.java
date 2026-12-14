package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.SimpleTier;

public interface TiersTA
{
	Tier MITHRILIUM = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 4096, 12.0F, 12, 30, () -> Ingredient.of(TagsTA.Items.INGOTS_MITHRILLIUM));
	Tier ADAMINITE = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 0, 12.0F, 24, 60, () -> Ingredient.of(TagsTA.Items.NUGGETS_ADAMINITE));
	
	Tier VOID_ELEMENTAL = new SimpleTier(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1800, 9.5F, 4.0F, 25, () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
}