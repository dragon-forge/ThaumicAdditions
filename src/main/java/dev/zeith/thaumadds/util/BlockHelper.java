package dev.zeith.thaumadds.util;

import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class BlockHelper
{
	public static BlockState copyStateProperties(BlockState src, BlockState dst)
	{
		for(Property<?> prop : src.getProperties())
			dst = copyStateProperty(src, dst, prop);
		return dst;
	}
	
	public static <T extends Comparable<T>> BlockState copyStateProperty(BlockState src, BlockState dst, Property<T> property)
	{
		try
		{
			if(dst.hasProperty(property))
				return dst.setValue(property, src.getValue(property));
		} catch(IllegalArgumentException ignored) {}
		
		return dst;
	}
	
	public static boolean isPassable(Level world, BlockPos pos, Direction direction)
	{
		if(world.isEmptyBlock(pos))
			return true;
		var state = world.getBlockState(pos);
		return !Block.isFaceFull(state.getBlockSupportShape(world, pos), direction);
	}
}
