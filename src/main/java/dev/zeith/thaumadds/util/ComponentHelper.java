package dev.zeith.thaumadds.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.jetbrains.annotations.Nullable;

public class ComponentHelper
{
	public static void replaceToolTier(ModifyDefaultComponentsEvent e, TieredItem item, Tier tier, float pAttackDamage, float pAttackSpeed)
	{
		replaceToolTier(e, item, tier, pAttackDamage, pAttackSpeed, null);
	}
	
	public static void replaceToolTier(ModifyDefaultComponentsEvent e, TieredItem item, Tier tier, float pAttackDamage, float pAttackSpeed, @Nullable Tool newTool)
	{
		if(newTool == null)
		{
			Tool tool = item.components().get(DataComponents.TOOL);
			TagKey<Block> mineableBlocks = null;
			for(Tool.Rule rule : tool.rules())
				if(rule.correctForDrops().orElse(false) && rule.speed().isPresent())
				{
					mineableBlocks = rule.blocks().unwrapKey().orElseThrow();
				}
			if(mineableBlocks == null)
				throw new RuntimeException("Failed to find block tags that tool " + item + " can mine and drop.");
			newTool = tier.createToolProperties(mineableBlocks);
		}
		final Tool finalTool = newTool;
		item.tier = tier;
		e.modify(item, b -> b
				.set(DataComponents.MAX_DAMAGE, tier.getUses())
				.set(DataComponents.TOOL, finalTool)
				.set(DataComponents.ATTRIBUTE_MODIFIERS, DiggerItem.createAttributes(tier, pAttackDamage, pAttackSpeed))
		);
	}
}