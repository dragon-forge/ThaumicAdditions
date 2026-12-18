package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectHeal;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

import java.util.*;

public class SealInstHeal
		extends SealEffectInstance<SealEffectHeal>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	public final LzExpression amount;
	public final LzExpression onWork;
	
	public SealInstHeal(ISealEntity seal, SealEffectHeal config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		amount = createExpression(config.amount());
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
		
		boolean healedAny = false;
		
		for(var entity : targets)
		{
			if(entity.isRemoved() || entity.getHealth() >= entity.getMaxHealth()) continue;
			
			entity.heal(Math.max(0, (float) amount.get()));
			
			healedAny = true;
			
			if(!config.targetAll()) break;
		}
		
		if(healedAny)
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