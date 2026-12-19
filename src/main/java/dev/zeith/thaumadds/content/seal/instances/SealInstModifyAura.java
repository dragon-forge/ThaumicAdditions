package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.lzvm.jvm.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectModifyAura;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.zeith.hammeranims.api.animation.interp.Query;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstModifyAura
		extends SealEffectInstance<SealEffectModifyAura>
		implements IServerTickingSealInstance
{
	public final LzExpression visDelta, fluxDelta;
	
	protected Vec3 lastPos = Vec3.ZERO;
	protected float releasedVis;
	protected float releasedFlux;
	
	public SealInstModifyAura(ISealEntity seal, SealEffectModifyAura config)
	{
		super(seal, config);
		visDelta = createExpression(config.visDelta());
		fluxDelta = createExpression(config.fluxDelta());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.x", readOnly(() -> lastPos.x));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.y));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.z));
		q.setVariable("seal.aura.released.vis", readOnly(() -> releasedVis));
		q.setVariable("seal.aura.released.flux", readOnly(() -> releasedFlux));
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone() || !checkCondition()) return;
		
		var pos = seal.getSealPos();
		boolean changed = false;
		
		double delta = visDelta.get();
		if(delta > LzMath.EPS)
		{
			AuraHelper.addVis(level, pos, (float) delta);
			changed = true;
		} else if(delta < -LzMath.EPS)
		{
			AuraHelper.drainVis(level, pos, -(float) delta, false);
			changed = true;
		}
		releasedVis = (float) delta;
		
		delta = fluxDelta.get();
		if(delta > LzMath.EPS)
		{
			AuraHelper.polluteAura(level, pos, (float) delta, config.visible());
			changed = true;
		} else if(delta < -LzMath.EPS)
		{
			AuraHelper.drainFlux(level, pos, -(float) delta, false);
			changed = true;
		}
		releasedFlux = (float) delta;
		
		if(changed)
			onWork.get();
	}
}