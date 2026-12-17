package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

public record SealEffectRedstone(int interval, MoExpression value)
{
	public static final MapCodec<SealEffectRedstone> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					CodecsTA.INTERVAL.forGetter(SealEffectRedstone::interval),
					MoExpression.CODEC.fieldOf("value").forGetter(SealEffectRedstone::value)
			).apply(inst, SealEffectRedstone::new)
	);
}