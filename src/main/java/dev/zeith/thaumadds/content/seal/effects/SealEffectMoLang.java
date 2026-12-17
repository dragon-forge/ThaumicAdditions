package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.*;

public record SealEffectMoLang(int interval, MoExpression onWork)
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					CodecsTA.INTERVAL.forGetter(SealEffectMoLang::interval),
					CodecsTA.ON_WORK.forGetter(SealEffectMoLang::onWork)
			).apply(inst, SealEffectMoLang::new)
	);
}