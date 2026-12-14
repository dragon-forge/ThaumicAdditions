package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.content.essentia.smeltery.*;
import dev.zeith.thaumadds.api.tile.ICustomSmelterHandler;
import dev.zeith.thaumadds.content.block.BlockSmelterTA;
import dev.zeith.thaumadds.mixins.thaumaturge.tile.BlockEntitySmelterAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import org.zeith.hammerlib.api.tiles.ISidedTickableTile;

public class TileSmelterTA
		extends BlockEntitySmelter
		implements ISidedTickableTile, ICustomSmelterHandler
{
	protected final BlockEntitySmelterAccessor accessor = (BlockEntitySmelterAccessor) this;
	
	public final BlockSmelterTA.SmelterPropertiesTA properties;
	
	public TileSmelterTA(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		
		if(state.getBlock() instanceof BlockSmelterTA block)
		{
			this.properties = block.getSmelterProps();
		} else
		{
			this.properties = BlockSmelterTA.SmelterPropertiesTA.builder().build();
		}
	}
	
	@Override
	public int scaled(SmelterGauge gauge, int scale)
	{
		if(gauge == SmelterGauge.ESSENTIA)
			return vis * scale / properties.capacity();
		return super.scaled(gauge, scale);
	}
	
	@Override
	public float essentiaYield()
	{
		return properties.efficiency();
	}
	
	@Override
	public int MAX_ESSENTIA()
	{
		return properties.capacity();
	}
	
	@Override
	public int ta$handOverInterval(int handOverInterval)
	{
		return Math.max(1, Math.round(handOverInterval * properties.handOverIntervalMultiplier()));
	}
	
	@Override
	public float VITIUM_RETENTION_FACTOR()
	{
		return properties.vitiumRetentionFactor();
	}
	
	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state, BlockEntity be)
	{
		if(level instanceof ServerLevel sl)
			accessor.ta$pub$serverTick(sl, pos, state);
	}
	
	@Override
	public void clientTick(Level level, BlockPos pos, BlockState state, BlockEntity be)
	{
	}
}