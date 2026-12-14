package dev.zeith.thaumadds.content.item;

import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;

import java.util.function.Supplier;

public class ItemVoidSeed
		extends ItemNameBlockItem
{
	protected final Supplier<Block> crop;
	
	public ItemVoidSeed(Supplier<Block> crop, Item.Properties properties)
	{
		super(Blocks.AIR, properties);
		this.crop = crop;
	}
	
	@Override
	public Block getBlock()
	{
		return crop.get();
	}
}