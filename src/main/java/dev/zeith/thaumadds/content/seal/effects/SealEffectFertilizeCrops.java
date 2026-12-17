package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.SealCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectFertilizeCrops(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectFertilizeCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectFertilizeCrops::radius),
					SealCodecs.INTERVAL.forGetter(SealEffectFertilizeCrops::interval),
					SealCodecs.ON_WORK.forGetter(SealEffectFertilizeCrops::onWork)
			).apply(inst, SealEffectFertilizeCrops::new)
	);
}
