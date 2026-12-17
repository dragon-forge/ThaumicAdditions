package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.SealCodecs;
import dev.zeith.thaumadds.util.molang.*;

import java.util.Map;

public record SealEffectMoLang(int interval, MoExpression onWork, Map<MoVariable, MoExpression> variables)
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					SealCodecs.INTERVAL.forGetter(SealEffectMoLang::interval),
					SealCodecs.ON_WORK.forGetter(SealEffectMoLang::onWork),
					SealCodecs.VARIABLES.forGetter(SealEffectMoLang::variables)
			).apply(inst, SealEffectMoLang::new)
	);
}