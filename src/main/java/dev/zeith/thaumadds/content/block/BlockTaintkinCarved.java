package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;

public class BlockTaintkinCarved
		extends HorizontalDirectionalBlock
{
	public static final MapCodec<BlockTaintkinCarved> CODEC = simpleCodec(BlockTaintkinCarved::new);
	
	public BlockTaintkinCarved(Properties properties)
	{
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
	}
	
	@Override
	protected MapCodec<? extends BlockTaintkinCarved> codec()
	{
		return CODEC;
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(FACING);
	}
}