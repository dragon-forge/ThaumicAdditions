package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectSensor;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

public class SealInstSensor
		extends SealEffectInstance<SealEffectSensor>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	public final LzVarOp sensorVar;
	
	public SealInstSensor(ISealEntity seal, SealEffectSensor config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		sensorVar = seal.getSealQuery().findVar(config.output().variable());
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0) return;
		defineWorkingArea();
		
		var box = cursor.boundary();
		
		sensorVar.set(level.getEntities((Entity) null, box, config.filter()).size());
	}
	
	@Override
	public void dispose()
	{
		super.dispose();
		sensorVar.reset();
	}
	
	protected void defineWorkingArea()
	{
		SealEffectInstance.fromSealAndRange(cursor, seal, config.radius(), -2, 2);
	}
}