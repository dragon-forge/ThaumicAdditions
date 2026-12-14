package dev.zeith.thaumadds.content.item;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemMaterial
		extends Item
{
	public ItemMaterial(Item.Properties properties, TagKey<Item> tag)
	{
		super(properties);
		if(tag != null)
			TagAdapter.bind(tag, this);
	}
}