package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectTillSoil(int radius, int interval, MoExpression onWork, MoExpression condition)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectTillSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoil::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectTillSoil::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectTillSoil::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectTillSoil::condition)
			).apply(inst, SealEffectTillSoil::new)
	);
}