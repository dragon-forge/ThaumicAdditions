package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.ISealEffect;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.*;

import java.util.Map;

public record SealEffectMoLang(int interval, MoExpression onWork, MoExpression condition, Map<MoVariable, MoExpression> variables)
		implements ISealEffect
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ThaumicCodecs.INTERVAL.forGetter(SealEffectMoLang::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectMoLang::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectMoLang::condition),
					ThaumicCodecs.VARIABLES.forGetter(SealEffectMoLang::variables)
			).apply(inst, SealEffectMoLang::new)
	);
}