package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.content.data.EntityFilter;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.List;

public record SealEffectMobEffect(
		int radius,
		int interval,
		List<MobEffectInstance> effects,
		boolean targetAll,
		EntityFilter filter,
		MoExpression onWork,
		MoExpression condition
)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectMobEffect> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectMobEffect::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectMobEffect::interval),
					ThaumicCodecs.oneOrMultiple(MobEffectInstance.CODEC, false).fieldOf("effects").forGetter(SealEffectMobEffect::effects),
					Codec.BOOL.optionalFieldOf("target_all", false).forGetter(SealEffectMobEffect::targetAll),
					EntityFilter.CODEC.fieldOf("filter").forGetter(SealEffectMobEffect::filter),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectMobEffect::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectMobEffect::condition)
			).apply(inst, SealEffectMobEffect::new)
	);
}