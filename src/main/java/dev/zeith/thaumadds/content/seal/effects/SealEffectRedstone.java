package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectRedstone(int interval, MoExpression value)
{
	public static final MapCodec<SealEffectRedstone> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ThaumicCodecs.INTERVAL.forGetter(SealEffectRedstone::interval),
					MoExpression.CODEC.fieldOf("value").forGetter(SealEffectRedstone::value)
			).apply(inst, SealEffectRedstone::new)
	);
}