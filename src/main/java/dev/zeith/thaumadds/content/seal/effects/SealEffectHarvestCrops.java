package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.SealCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectHarvestCrops(int radius, boolean replant, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectHarvestCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHarvestCrops::radius),
					Codec.BOOL.optionalFieldOf("replant", false).forGetter(SealEffectHarvestCrops::replant),
					SealCodecs.INTERVAL.forGetter(SealEffectHarvestCrops::interval),
					SealCodecs.ON_WORK.forGetter(SealEffectHarvestCrops::onWork)
			).apply(inst, SealEffectHarvestCrops::new)
	);
}