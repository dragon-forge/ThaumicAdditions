package dev.zeith.thaumadds.content.tile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.zeith.hammerlib.tiles.TileSyncableTickable;

public class TileDarknessGenerator
		extends TileSyncableTickable
{
	public TileDarknessGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
}