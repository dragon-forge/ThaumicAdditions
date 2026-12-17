package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstMoLang;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectMoLang(int interval, MoExpression onWork)
		implements ISealEffect<SealInstMoLang>
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ISealEffect.INTERVAL.forGetter(SealEffectMoLang::interval),
					ISealEffect.ON_WORK.forGetter(SealEffectMoLang::onWork)
			).apply(inst, SealEffectMoLang::new)
	);
	
	@Override
	public SealEffectType<SealEffectMoLang, SealInstMoLang> type()
	{
		return SealEffectsTA.MOLANG;
	}
	
	@Override
	public SealInstMoLang createInstance(ISealEntity seal)
	{
		return new SealInstMoLang(seal, this);
	}
}
