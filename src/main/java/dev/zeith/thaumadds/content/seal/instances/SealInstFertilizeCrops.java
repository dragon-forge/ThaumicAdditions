package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectFertilizeCrops;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BonemealableBlock;

public class SealInstFertilizeCrops
		extends SealEffectInstance<SealEffectFertilizeCrops>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	public final LzExpression onWork;
	
	public SealInstFertilizeCrops(ISealEntity seal, SealEffectFertilizeCrops config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone()) return;
		defineWorkingArea();
		
		var random = level.random;
		
		for(int i = 0; i < 8; i++)
		{
			var pos = cursor.next().immutable();
			if(!level.isLoaded(pos)) continue;
			
			var state = level.getBlockState(pos);
			if(!(state.getBlock() instanceof BonemealableBlock grow) || !grow.isValidBonemealTarget(level, pos, state)) continue;
			
			grow.performBonemeal(level, random, pos, state);
			
			onWork.get();
			stayWorking();
			
			break;
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}