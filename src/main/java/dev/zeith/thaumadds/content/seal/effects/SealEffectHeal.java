package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.content.data.EntityFilter;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectHeal(
		int radius,
		int interval,
		MoExpression amount,
		boolean targetAll,
		EntityFilter filter,
		MoExpression onWork,
		MoExpression condition
)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectHeal> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHeal::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectHeal::interval),
					MoExpression.CODEC.optionalFieldOf("amount", MoExpression.ONE).forGetter(SealEffectHeal::amount),
					Codec.BOOL.optionalFieldOf("target_all", false).forGetter(SealEffectHeal::targetAll),
					EntityFilter.CODEC.fieldOf("filter").forGetter(SealEffectHeal::filter),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectHeal::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectHeal::condition)
			).apply(inst, SealEffectHeal::new)
	);
}