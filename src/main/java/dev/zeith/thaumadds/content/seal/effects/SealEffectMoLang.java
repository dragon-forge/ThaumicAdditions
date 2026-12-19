package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.*;

import java.util.Map;

public record SealEffectMoLang(int interval, boolean tickServer, boolean tickClient, MoExpression onWork, MoExpression condition, Map<MoVariable, MoExpression> variables)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectMoLang> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					ThaumicCodecs.INTERVAL.forGetter(SealEffectMoLang::interval),
					Codec.BOOL.optionalFieldOf("tick_server", true).forGetter(SealEffectMoLang::tickServer),
					Codec.BOOL.optionalFieldOf("tick_client", false).forGetter(SealEffectMoLang::tickClient),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectMoLang::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectMoLang::condition),
					ThaumicCodecs.VARIABLES_OPT.forGetter(SealEffectMoLang::variables)
			).apply(inst, SealEffectMoLang::new)
	);
}