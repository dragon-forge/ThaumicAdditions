package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

public record SealEffectFertilizeCrops(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectFertilizeCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectFertilizeCrops::radius),
					CodecsTA.INTERVAL.forGetter(SealEffectFertilizeCrops::interval),
					CodecsTA.ON_WORK.forGetter(SealEffectFertilizeCrops::onWork)
			).apply(inst, SealEffectFertilizeCrops::new)
	);
}
