package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.SealCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectTillSoil(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectTillSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoil::radius),
					SealCodecs.INTERVAL.forGetter(SealEffectTillSoil::interval),
					SealCodecs.ON_WORK.forGetter(SealEffectTillSoil::onWork)
			).apply(inst, SealEffectTillSoil::new)
	);
}