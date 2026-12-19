package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectModifyAura(
		MoExpression visDelta,
		MoExpression fluxDelta,
		boolean visible,
		int interval,
		MoExpression onWork,
		MoExpression condition
)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectModifyAura> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					MoExpression.CODEC.optionalFieldOf("vis", MoExpression.ZERO).forGetter(SealEffectModifyAura::visDelta),
					MoExpression.CODEC.optionalFieldOf("flux", MoExpression.ZERO).forGetter(SealEffectModifyAura::fluxDelta),
					Codec.BOOL.optionalFieldOf("visible", true).forGetter(SealEffectModifyAura::visible),
					Codec.intRange(1, 72000).optionalFieldOf("interval", 20).forGetter(SealEffectModifyAura::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectModifyAura::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectModifyAura::condition)
			).apply(inst, SealEffectModifyAura::new)
	);
}