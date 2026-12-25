package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.content.data.EntityFilter;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectBurn(
		int radius,
		int interval,
		MoExpression damage,
		int ignite,
		boolean targetAll,
		EntityFilter filter,
		MoExpression onWork,
		MoExpression condition
)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectBurn> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectBurn::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectBurn::interval),
					MoExpression.CODEC.optionalFieldOf("damage", MoExpression.ONE).forGetter(SealEffectBurn::damage),
					Codec.intRange(0, 72000).optionalFieldOf("ignite", 60).forGetter(SealEffectBurn::ignite),
					Codec.BOOL.optionalFieldOf("target_all", false).forGetter(SealEffectBurn::targetAll),
					EntityFilter.CODEC.fieldOf("filter").forGetter(SealEffectBurn::filter),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectBurn::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectBurn::condition)
			).apply(inst, SealEffectBurn::new)
	);
}