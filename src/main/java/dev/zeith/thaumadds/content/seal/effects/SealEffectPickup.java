package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.SealCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectPickup(int radius, int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectPickup> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectPickup::radius),
					SealCodecs.INTERVAL.forGetter(SealEffectPickup::interval),
					SealCodecs.ON_WORK.forGetter(SealEffectPickup::onWork)
			).apply(inst, SealEffectPickup::new)
	);
}
