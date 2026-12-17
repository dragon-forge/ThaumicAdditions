package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

import java.util.Map;

public record SealEffectMoLang(int interval, MoExpression onWork, Map<MoVariable, MoExpression> variables)
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					CodecsTA.INTERVAL.forGetter(SealEffectMoLang::interval),
					CodecsTA.ON_WORK.forGetter(SealEffectMoLang::onWork),
					Codec.unboundedMap(MoVariable.CODEC, MoExpression.CODEC).fieldOf("variables").forGetter(SealEffectMoLang::variables)
			).apply(inst, SealEffectMoLang::new)
	);
}