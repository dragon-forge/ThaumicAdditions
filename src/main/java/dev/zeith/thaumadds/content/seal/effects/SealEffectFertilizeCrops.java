package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstFertilizeCrops;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectFertilizeCrops(int radius, int interval, MoExpression onWork)
		implements ISealEffect<SealInstFertilizeCrops>
{
	public static final MapCodec<SealEffectFertilizeCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectFertilizeCrops::radius),
					ISealEffect.INTERVAL.forGetter(SealEffectFertilizeCrops::interval),
					ISealEffect.ON_WORK.forGetter(SealEffectFertilizeCrops::onWork)
			).apply(inst, SealEffectFertilizeCrops::new)
	);
	
	@Override
	public SealEffectType<SealEffectFertilizeCrops, SealInstFertilizeCrops> type()
	{
		return SealEffectsTA.FERTILIZE_CROPS;
	}
	
	@Override
	public SealInstFertilizeCrops createInstance(ISealEntity seal)
	{
		return new SealInstFertilizeCrops(seal, this);
	}
}
