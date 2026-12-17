package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.lzvm.jvm.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectModifyAura;
import net.minecraft.server.level.ServerLevel;

public class SealInstModifyAura
		extends SealEffectInstance<SealEffectModifyAura>
		implements IServerTickingSealInstance
{
	public final LzExpression visDelta, fluxDelta;
	
	public SealInstModifyAura(ISealEntity seal, SealEffectModifyAura config)
	{
		super(seal, config);
		visDelta = createExpression(config.visDelta());
		fluxDelta = createExpression(config.fluxDelta());
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone()) return;
		
		var pos = seal.getSealPos();
		
		double delta = visDelta.get();
		if(delta > LzMath.EPS)
			AuraHelper.addVis(level, pos, (float) delta);
		else if(delta < -LzMath.EPS)
			AuraHelper.drainVis(level, pos, -(float) delta, false);
		
		delta = fluxDelta.get();
		if(delta > LzMath.EPS)
			AuraHelper.polluteAura(level, pos, (float) delta, config.showPollution());
		else if(delta < -LzMath.EPS)
			AuraHelper.drainFlux(level, pos, -(float) delta, false);
	}
}