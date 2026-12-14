package dev.zeith.thaumadds.content.fluid;

import com.leclowndu93150.thaumaturge.content.world.crystal.BlockCrystal;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

import java.util.*;

public class FluidCrystalWaterSource
		extends BaseFlowingFluid.Source
{
	public FluidCrystalWaterSource(Properties properties)
	{
		super(properties);
	}
	
	@Override
	protected boolean isRandomlyTicking()
	{
		return true;
	}
	
	@Override
	protected void randomTick(Level world, BlockPos pos, FluidState state, RandomSource rand)
	{
		if(!world.isClientSide() && rand.nextInt(5) == 0)
			for(int x = -1; x <= 1; x++)
				for(int z = -1; z <= 1; z++)
				{
					if(x == 0 && z == 0) continue;
					BlockPos ppos = pos.offset(x, 1, z);
					if(growCrystal(world, ppos))
						return;
				}
	}
	
	public boolean growCrystal(Level world, BlockPos pos)
	{
		var state = world.getBlockState(pos);
		if(!(state.getBlock() instanceof BlockCrystal bc)) return false;
		
		int size = bc.growth(state);
		if(!BlockCrystal.SIZE.getPossibleValues().contains(size + 1)) return false;
		
		List<BlockPos> poses = findCrystalWaterSourcesAroundCrystal(world, pos);
		if(poses.size() < 2) return false;
		
		var rand = world.random;
		
		BlockPos bp = poses.remove(rand.nextInt(poses.size()));
		if(rand.nextBoolean())
		{
			world.setBlockAndUpdate(bp, Blocks.AIR.defaultBlockState());
		}
		
		world.setBlockAndUpdate(pos, state.setValue(BlockCrystal.SIZE, size + 1));

//			Vec3d vp = new Vec3d(bp).add(0.5, 0.5, 0.5);
//
//			TAReconstructed.proxy.getFX().spawnColorCloud(world,
//					vp,
//					vp.add(0, 0.5, 0),
//					CLOUD_COLOR,
//					true
//			);
		
		return true;
	}
	
	public List<BlockPos> findCrystalWaterSourcesAroundCrystal(Level world, BlockPos crystalPos)
	{
		crystalPos = crystalPos.immutable();
		List<BlockPos> positions = new ArrayList<>(8);
		for(int x = -1; x <= 1; x++)
			for(int z = -1; z <= 1; z++)
			{
				if(x == 0 && z == 0) continue;
				BlockPos ppos = crystalPos.offset(x, -1, z);
				var fs = world.getFluidState(ppos);
				if(!fs.isSourceOfType(this))
					continue;
				positions.add(ppos);
			}
		return positions;
	}
}