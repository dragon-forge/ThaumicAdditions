package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.ISealEffect;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;
import org.jetbrains.annotations.Range;

public record SealEffectPortalConfigured(@Range(from = -1, to = 32) int channelIndex, int viewDistance, int cooldown, MoExpression onWork, MoExpression condition)
		implements ISealEffect
{
	public static final MapCodec<SealEffectPortalConfigured> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(-1, 32).fieldOf("channel_index").forGetter(SealEffectPortalConfigured::channelIndex),
					Codec.intRange(0, 48).fieldOf("view_distance").forGetter(SealEffectPortalConfigured::viewDistance),
					ThaumicCodecs.COOLDOWN.forGetter(SealEffectPortalConfigured::cooldown),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectPortalConfigured::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectPortalConfigured::condition)
			).apply(inst, SealEffectPortalConfigured::new)
	);
}