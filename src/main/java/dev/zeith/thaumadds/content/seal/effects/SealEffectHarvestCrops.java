package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectHarvestCrops(int radius, boolean replant, int interval, MoExpression onWork, MoExpression condition)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectHarvestCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHarvestCrops::radius),
					Codec.BOOL.optionalFieldOf("replant", false).forGetter(SealEffectHarvestCrops::replant),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectHarvestCrops::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectHarvestCrops::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectHarvestCrops::condition)
			).apply(inst, SealEffectHarvestCrops::new)
	);
}