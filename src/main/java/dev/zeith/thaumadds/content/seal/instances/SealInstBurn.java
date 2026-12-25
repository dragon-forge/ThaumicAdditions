package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectBurn;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.zeith.hammeranims.api.animation.interp.Query;

import java.util.*;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstBurn
		extends SealEffectInstance<SealEffectBurn>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	public final LzExpression damage;
	
	protected Vec3 lastPos = Vec3.ZERO;
	
	public SealInstBurn(ISealEntity seal, SealEffectBurn config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		damage = createExpression(config.damage());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.x", readOnly(() -> lastPos.x));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.y));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.z));
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone()) return;
		defineWorkingArea();
		if(!checkCondition()) return;
		
		var box = cursor.boundary();
		var center = box.getCenter();
		
		var targets = level.getEntitiesOfClass(LivingEntity.class, box, config.filter());
		if(!(targets instanceof ArrayList<LivingEntity>)) targets = new ArrayList<>(targets);
		targets.sort(Comparator.comparingDouble(e -> e.distanceToSqr(center)));
		
		float amount = Math.max(0, (float) damage.get());
		
		boolean scouredAny = false;
		
		if(amount > 0)
			for(var entity : targets)
			{
				if(entity.isRemoved()) continue;
				if(!entity.hurt(level.damageSources().onFire(), amount)) continue;
				
				if(config.ignite() > 0)
					entity.igniteForTicks(config.ignite());
				
				lastPos = entity.getBoundingBox().getCenter();
				onWork.get();
				lastPos = Vec3.ZERO;
				
				scouredAny = true;
				if(!config.targetAll()) break;
			}
		
		if(scouredAny)
		{
			stayWorking();
		}
	}
	
	protected void defineWorkingArea()
	{
		SealEffectInstance.fromSealAndRange(cursor, seal, config.radius(), -1, 2);
	}
}