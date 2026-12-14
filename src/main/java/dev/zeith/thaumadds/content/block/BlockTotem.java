package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.api.utils.IOcasionalPositionedEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.zeith.hammerlib.api.blocks.ICustomBlockItem;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;

public class BlockTotem
		extends Block
		implements ICustomBlockItem
{
	public static final int TICK_RATE = 200;
	
	private final IOcasionalPositionedEvent tick;
	
	public BlockTotem(Properties properties, IOcasionalPositionedEvent tick)
	{
		super(properties);
		BlockHarvestAdapter.bindToolType(BlockHarvestAdapter.MineableType.AXE, this);
		this.tick = tick;
	}
	
	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
	{
//		super.onPlace(state, level, pos, oldState, movedByPiston);
//		if(!level.isClientSide())
//			level.scheduleTick(pos, this, TICK_RATE);
	}
	
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
	{
		tick.updateTick(level, pos, state, random);
//		level.scheduleTick(pos, this, TICK_RATE);
	}
	
	@Override
	public BlockItem createBlockItem()
	{
		return new BlockItem(this, new Item.Properties());
	}
}