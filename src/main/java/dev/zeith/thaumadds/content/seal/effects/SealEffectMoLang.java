package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.*;

import java.util.Map;

public record SealEffectMoLang(int interval, MoExpression onWork, Map<MoVariable, MoExpression> variables)
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ThaumicCodecs.INTERVAL.forGetter(SealEffectMoLang::interval),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectMoLang::onWork),
					ThaumicCodecs.VARIABLES.forGetter(SealEffectMoLang::variables)
			).apply(inst, SealEffectMoLang::new)
	);
}