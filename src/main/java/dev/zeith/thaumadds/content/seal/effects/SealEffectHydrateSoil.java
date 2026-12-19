package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.ISealEffectCondition;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;

public record SealEffectHydrateSoil(int radius, MoExpression condition)
		implements ISealEffectCondition
{
	public static final MapCodec<SealEffectHydrateSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHydrateSoil::radius),
					ThaumicCodecs.CONDITION.forGetter(SealEffectHydrateSoil::condition)
			).apply(inst, SealEffectHydrateSoil::new)
	);
}