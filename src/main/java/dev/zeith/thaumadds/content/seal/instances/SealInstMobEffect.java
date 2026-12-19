package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.lzvm.op.ReadonlyLzVarOp;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectMobEffect;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.zeith.hammeranims.api.animation.interp.Query;

import java.util.*;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstMobEffect
		extends SealEffectInstance<SealEffectMobEffect>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected Vec3 lastPos = Vec3.ZERO;
	public final LzExpression onWork;
	
	public SealInstMobEffect(ISealEntity seal, SealEffectMobEffect config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.item.exists", ReadonlyLzVarOp.ofBool(() -> lastPos != Vec3.ZERO));
		q.setVariable("seal.item.x", readOnly(() -> lastPos.x));
		q.setVariable("seal.item.y", readOnly(() -> lastPos.y));
		q.setVariable("seal.item.z", readOnly(() -> lastPos.z));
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
			
			lastPos = entity.getBoundingBox().getCenter();
			onWork.get();
			
			if(!config.targetAll()) break;
		}
		
		if(affectedAny)
		{
			stayWorking();
		}
	}
	
	protected void defineWorkingArea()
	{
		SealEffectInstance.fromSealAndRange(cursor, seal, config.radius(), -1, 2);
	}
}