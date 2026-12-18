package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectMobEffect;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

public class SealInstMobEffect
		extends SealEffectInstance<SealEffectMobEffect>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	public final LzExpression onWork;
	
	public SealInstMobEffect(ISealEntity seal, SealEffectMobEffect config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.isReceivingRedstone()) return;
		if(seal.tickCount() % config.interval() != 0) return;
		
		defineWorkingArea();
		
		var box = cursor.boundary();
		var center = box.getCenter();
		
		var targets = level.getEntitiesOfClass(LivingEntity.class, box, config.filter());
		if(!(targets instanceof ArrayList<LivingEntity>)) targets = new ArrayList<>(targets);
		targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(center)));
		
		boolean affectedAny = false;
		
		for(var entity : targets)
		{
			if(entity.isRemoved()) continue;
			
			for(var effect : config.effects())
				entity.addEffect(new MobEffectInstance(effect));
			
			affectedAny = true;
			
			if(!config.targetAll()) break;
		}
		
		if(affectedAny)
		{
			onWork.get();
			stayWorking();
		}
	}
	
	protected void defineWorkingArea()
	{
		SealEffectInstance.fromSealAndRange(cursor, seal, config.radius(), -1, 2);
	}
}