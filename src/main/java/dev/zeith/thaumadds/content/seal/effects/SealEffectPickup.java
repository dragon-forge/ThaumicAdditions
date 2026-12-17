package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

public record SealEffectPickup(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectPickup> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectPickup::radius),
					CodecsTA.INTERVAL.forGetter(SealEffectPickup::interval),
					CodecsTA.ON_WORK.forGetter(SealEffectPickup::onWork)
			).apply(inst, SealEffectPickup::new)
	);
}
