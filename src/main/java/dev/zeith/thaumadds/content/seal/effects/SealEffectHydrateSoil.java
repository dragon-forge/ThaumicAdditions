package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record SealEffectHydrateSoil(int radius)
{
	public static final MapCodec<SealEffectHydrateSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHydrateSoil::radius)
			).apply(inst, SealEffectHydrateSoil::new)
	);
}