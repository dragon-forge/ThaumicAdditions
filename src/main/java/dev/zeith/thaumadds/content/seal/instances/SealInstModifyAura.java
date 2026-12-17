package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.lzvm.jvm.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.content.seal.effects.SealEffectModifyAura;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;

public class SealInstModifyAura
		extends SealEffectInstance<SealEffectModifyAura>
{
	protected LzExpression visDelta, fluxDelta;
	
	public SealInstModifyAura(ISealEntity seal, SealEffectModifyAura config)
	{
		super(seal, config);
	}
	
	@Override
	protected void initExpressions(@NotNull Query query, SealEffectModifyAura config)
	{
		visDelta = createExpression(query, config.visDelta(), 0);
		fluxDelta = createExpression(query, config.fluxDelta(), 0);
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