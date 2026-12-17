package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstTillSoil;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectTillSoil(int radius, int interval, MoExpression onWork)
		implements ISealEffect<SealInstTillSoil>
{
	public static final MapCodec<SealEffectTillSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoil::radius),
					ISealEffect.INTERVAL.forGetter(SealEffectTillSoil::interval),
					ISealEffect.ON_WORK.forGetter(SealEffectTillSoil::onWork)
			).apply(inst, SealEffectTillSoil::new)
	);
	
	@Override
	public SealEffectType<SealEffectTillSoil, SealInstTillSoil> type()
	{
		return SealEffectsTA.TILL_SOIL;
	}
	
	@Override
	public SealInstTillSoil createInstance(ISealEntity seal)
	{
		return new SealInstTillSoil(seal, this);
	}
}
