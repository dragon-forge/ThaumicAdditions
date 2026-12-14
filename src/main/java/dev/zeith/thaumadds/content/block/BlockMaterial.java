package dev.zeith.thaumadds.content.block;

import lombok.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.zeith.hammerlib.api.blocks.ICustomBlockItem;
import org.zeith.hammerlib.core.adapter.TagAdapter;

import java.util.List;

public class BlockMaterial
		extends Block
		implements ICustomBlockItem
{
	public final List<TagKey<Item>> itemTags;
	
	@Builder
	public BlockMaterial(
			BlockBehaviour.Properties properties,
			@Singular List<TagKey<Block>> blockTags,
			@Singular List<TagKey<Item>> itemTags
	)
	{
		super(properties);
		this.itemTags = itemTags;
		if(blockTags != null && !blockTags.isEmpty())
			for(TagKey<Block> tag : blockTags)
				TagAdapter.bind(tag, this);
	}
	
	@Override
	public BlockItem createBlockItem()
	{
		Item.Properties props = new Item.Properties();
		var item = new BlockItem(this, props);
		if(itemTags != null && !itemTags.isEmpty())
			for(var tag : itemTags)
				TagAdapter.bind(tag, item);
		return item;
	}
	
	public static BlockMaterialBuilder builder(BlockBehaviour.Properties properties)
	{
		return new BlockMaterialBuilder().properties(properties);
	}
}