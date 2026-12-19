package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectFertilizeCrops(int radius, int interval, MoExpression onWork, MoExpression condition)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectFertilizeCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectFertilizeCrops::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectFertilizeCrops::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectFertilizeCrops::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectFertilizeCrops::condition)
			).apply(inst, SealEffectFertilizeCrops::new)
	);
}