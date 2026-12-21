package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.content.data.ItemFilter;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectPlace(int radius, int interval, MoExpression onWork, MoExpression condition, ItemFilter filter)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectPlace> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectPlace::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectPlace::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectPlace::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectPlace::condition),
					ItemFilter.CODEC.fieldOf("filter").forGetter(SealEffectPlace::filter)
			).apply(inst, SealEffectPlace::new)
	);
}