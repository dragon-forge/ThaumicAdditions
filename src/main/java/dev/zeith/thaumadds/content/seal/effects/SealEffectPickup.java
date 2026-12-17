package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstPickup;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectPickup(int radius, int interval, MoExpression onWork)
		implements ISealEffect<SealInstPickup>
{
	public static final MapCodec<SealEffectPickup> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectPickup::radius),
					ISealEffect.INTERVAL.forGetter(SealEffectPickup::interval),
					ISealEffect.ON_WORK.forGetter(SealEffectPickup::onWork)
			).apply(inst, SealEffectPickup::new)
	);
	
	@Override
	public SealEffectType<SealEffectPickup, SealInstPickup> type()
	{
		return SealEffectsTA.PICKUP_ITEMS;
	}
	
	@Override
	public SealInstPickup createInstance(ISealEntity seal)
	{
		return new SealInstPickup(seal, this);
	}
}
