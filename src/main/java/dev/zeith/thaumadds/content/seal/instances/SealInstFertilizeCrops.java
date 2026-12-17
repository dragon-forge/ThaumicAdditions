package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.content.seal.effects.SealEffectFertilizeCrops;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BonemealableBlock;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;

public class SealInstFertilizeCrops
		extends SealEffectInstance<SealEffectFertilizeCrops>
{
	public final PosCursor cursor = new PosCursor();
	
	protected LzExpression onWork;
	
	public SealInstFertilizeCrops(ISealEntity seal, SealEffectFertilizeCrops config)
	{
		super(seal, config);
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	protected void initExpressions(@NotNull Query query, SealEffectFertilizeCrops config)
	{
		onWork = createExpression(query, config.onWork(), 1.0);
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
			
			break;
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}