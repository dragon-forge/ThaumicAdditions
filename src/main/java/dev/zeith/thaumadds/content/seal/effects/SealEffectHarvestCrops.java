package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstHarvestCrops;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectHarvestCrops(int radius, boolean replant, int interval, MoExpression onWork)
		implements ISealEffect<SealInstHarvestCrops>
{
	public static final MapCodec<SealEffectHarvestCrops> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHarvestCrops::radius),
					Codec.BOOL.optionalFieldOf("replant", false).forGetter(SealEffectHarvestCrops::replant),
					ISealEffect.INTERVAL.forGetter(SealEffectHarvestCrops::interval),
					ISealEffect.ON_WORK.forGetter(SealEffectHarvestCrops::onWork)
			).apply(inst, SealEffectHarvestCrops::new)
	);
	
	@Override
	public SealEffectType<SealEffectHarvestCrops, SealInstHarvestCrops> type()
	{
		return SealEffectsTA.HARVEST_CROPS;
	}
	
	@Override
	public SealInstHarvestCrops createInstance(ISealEntity seal)
	{
		return new SealInstHarvestCrops(seal, this);
	}
}
