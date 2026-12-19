package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectPickup(int radius, int interval, MoExpression onPickup, MoExpression onTug, MoExpression condition)
		implements ISealEffectCondition, ISealEffectInterval
{
	public static final MapCodec<SealEffectPickup> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectPickup::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectPickup::interval),
					MoExpression.LIST_SUPPORTING_CODEC.optionalFieldOf("on_pickup", MoExpression.ZERO).forGetter(SealEffectPickup::onPickup),
					MoExpression.LIST_SUPPORTING_CODEC.optionalFieldOf("on_tug", MoExpression.ZERO).forGetter(SealEffectPickup::onTug),
					ThaumicCodecs.CONDITION.forGetter(SealEffectPickup::condition)
			).apply(inst, SealEffectPickup::new)
	);
}