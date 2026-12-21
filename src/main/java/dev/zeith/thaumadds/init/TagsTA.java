package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.zeith.hammerlib.core.RecipeHelper;
import org.zeith.hammerlib.util.mcf.Resources;

public interface TagsTA
{
	interface Items
	{
		TagKey<Item> NUGGETS_ADAMINITE = commonTag("nuggets/adaminite");
		TagKey<Item> NUGGETS_MITHRILLIUM = commonTag("nuggets/mithrillium");
		TagKey<Item> NUGGETS_MITHMINITE = commonTag("nuggets/mithminite");
		
		TagKey<Item> INGOTS_ADAMINITE = commonTag("ingots/adaminite");
		TagKey<Item> INGOTS_MITHRILLIUM = commonTag("ingots/mithrillium");
		TagKey<Item> INGOTS_MITHMINITE = commonTag("ingots/mithminite");
		
		TagKey<Item> STORAGE_BLOCKS_ADAMINITE = commonTag("storage_blocks/adaminite");
		TagKey<Item> STORAGE_BLOCKS_MITHRILLIUM = commonTag("storage_blocks/mithrillium");
		TagKey<Item> STORAGE_BLOCKS_MITHMINITE = commonTag("storage_blocks/mithminite");
		
		TagKey<Item> PLATES_ADAMINITE = commonTag("plates/adaminite");
		TagKey<Item> PLATES_MITHRILLIUM = commonTag("plates/mithrillium");
		TagKey<Item> PLATES_MITHMINITE = commonTag("plates/mithminite");
		
		TagKey<Item> VIS_SALT_TARGETS = tag("vis_salt_targets");
		TagKey<Item> PHANTOM_INK_TARGETS = tag("phantom_ink_targets");
		TagKey<Item> PLANTABLE = tag("plantable");
		
		private static TagKey<Item> tag(String name)
		{
			return ItemTags.create(InfoTA.id(name));
		}
		
		private static TagKey<Item> commonTag(String name)
		{
			return ItemTags.create(Resources.location(RecipeHelper.NEOFORGE_MOD_ID_FOR_TAGS, name));
		}
	}
	
	interface Blocks
	{
		TagKey<Block> STORAGE_BLOCKS_ADAMINITE = commonTag("storage_blocks/adaminite");
		TagKey<Block> STORAGE_BLOCKS_MITHRILLIUM = commonTag("storage_blocks/mithrillium");
		TagKey<Block> STORAGE_BLOCKS_MITHMINITE = commonTag("storage_blocks/mithminite");
		
		TagKey<Block> SMELTERS = tag("smeters");
		TagKey<Block> MAGICAL_DEVICES = tag("magical_devices");
		
		private static TagKey<Block> tag(String name)
		{
			return BlockTags.create(InfoTA.id(name));
		}
		
		private static TagKey<Block> commonTag(String name)
		{
			return BlockTags.create(Resources.location(RecipeHelper.NEOFORGE_MOD_ID_FOR_TAGS, name));
		}
	}
	
	interface EntityTypes
	{
		TagKey<EntityType<?>> PIGLINS = tag("piglins");
		TagKey<EntityType<?>> PORTAL_SEAL_BLOCKLIST = tag("portal_seal_blocklist");
		TagKey<EntityType<?>> PICKUP_BLOCKLIST = tag("pickup_blocklist");
		
		private static TagKey<EntityType<?>> tag(String name)
		{
			return TagKey.create(Registries.ENTITY_TYPE, InfoTA.id(name));
		}
	}
}