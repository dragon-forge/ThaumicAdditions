package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectFertilizeCrops;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BonemealableBlock;
import org.zeith.hammeranims.api.animation.interp.Query;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstFertilizeCrops
		extends SealEffectInstance<SealEffectFertilizeCrops>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected BlockPos lastPos = BlockPos.ZERO;
	public final LzExpression onWork;
	
	public SealInstFertilizeCrops(ISealEntity seal, SealEffectFertilizeCrops config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.x", readOnly(() -> lastPos.getX()));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.getY()));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.getZ()));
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
			
			lastPos = pos;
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