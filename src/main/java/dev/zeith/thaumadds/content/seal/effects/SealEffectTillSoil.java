package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

public record SealEffectTillSoil(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectTillSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoil::radius),
					CodecsTA.INTERVAL.forGetter(SealEffectTillSoil::interval),
					CodecsTA.ON_WORK.forGetter(SealEffectTillSoil::onWork)
			).apply(inst, SealEffectTillSoil::new)
	);
}