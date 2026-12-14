package dev.zeith.thaumadds.api.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.essentia.smeltery.*;
import dev.zeith.thaumadds.mixins.thaumaturge.tile.BlockEntitySmelterAccessor;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public interface ICustomSmelterHandler
{
	int INPUT_SLOT = 0;
	int FUEL_SLOT = 1;
	int SLOT_COUNT = 2;
	
	default float VITIUM_RETENTION_FACTOR()
	{
		return 0.66F;
	}
	
	default int MAX_ESSENTIA()
	{
		return 256;
	}
	
	default int ta$handOverInterval(int handOverInterval)
	{
		return handOverInterval;
	}
	
	default void ta$smeltOne(ServerLevel server, BlockPos pos, BlockState state)
	{
		BlockEntitySmelter smelter = (BlockEntitySmelter) this;
		BlockEntitySmelterAccessor accessor = (BlockEntitySmelterAccessor) this;
		
		ItemStack input = accessor.ta$pub$stackIn(INPUT_SLOT);
		AspectList content = AspectIndexAccess.of(input);
		if(content.isEmpty())
		{
			return;
		}
		Direction[] vents = accessor.ta$pub$sidesWith(state.getValue(BlockSmelter.FACING), false);
		RandomSource random = server.getRandom();
		float efficiency = smelter.essentiaYield();
		AspectList kept = AspectList.EMPTY;
		
		FateTally tally = new FateTally();
		for(AspectInstance entry : content.entries())
		{
			float survival = entry.aspect().is(TTAspects.VITIUM) ? efficiency * VITIUM_RETENTION_FACTOR() : efficiency;
			int survivors = 0;
			if(efficiency > 1.0F)
			{
				int guaranteed = (int) survival;
				float fraction = Math.max(0.0F, survival - guaranteed);
				int points = entry.amount();
				survivors += guaranteed * points;
				for(int pt = 0; pt < points; pt++)
					if(random.nextFloat() < fraction)
						survivors++;
			} else
			{
				for(int pt = 0; pt < entry.amount(); pt++)
				{
					var fate = ta$rollFate(server, pos, vents, random, survival);
					tally.record(fate);
					if(fate == PointFate.KEPT) survivors++;
				}
			}
			if(survivors > 0)
				kept = kept.add(entry.aspect(), survivors);
		}
		smelter.essentiaStock = smelter.essentiaStock.add(kept);
		smelter.vis = smelter.essentiaStock.totalAmount();
		BlockEntitySmelterAccessor.ta$pub$pollute(server, pos, tally.polluted);
		input.shrink(1);
		accessor.ta$pub$putStack(INPUT_SLOT, input);
		smelter.syncToClient();
	}
	
	default int ta$smeltablePoints()
	{
		BlockEntitySmelter smelter = (BlockEntitySmelter) this;
		BlockEntitySmelterAccessor accessor = (BlockEntitySmelterAccessor) this;
		
		ItemStack input = accessor.ta$pub$stackIn(INPUT_SLOT);
		if(input.isEmpty())
			return 0;
		
		int points = AspectIndexAccess.of(input).totalAmount();
		return points <= MAX_ESSENTIA() - smelter.vis ? points : 0;
	}
	
	default PointFate ta$rollFate(ServerLevel server, BlockPos pos, Direction[] vents, RandomSource random, float survival)
	{
		if(random.nextFloat() < survival)
			return PointFate.KEPT;
		return BlockEntitySmelterAccessor.ta$pub$ventAbsorbs(server, pos, vents, random) ? PointFate.VENTED : PointFate.POLLUTED;
	}
	
	enum PointFate
	{
		KEPT,
		VENTED,
		POLLUTED
	}
	
	final class FateTally
	{
		public int kept;
		public int polluted;
		
		public void record(PointFate fate)
		{
			switch(fate)
			{
				case KEPT -> kept++;
				case POLLUTED -> polluted++;
				case VENTED -> {}
			}
		}
	}
}