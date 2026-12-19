package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.ISealEffectInterval;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.content.data.EntityFilter;
import dev.zeith.thaumadds.util.molang.MoVariable;

public record SealEffectSensor(int radius, int interval, EntityFilter filter, MoVariable output)
		implements ISealEffectInterval
{
	public static final MapCodec<SealEffectSensor> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectSensor::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectSensor::interval),
					EntityFilter.CODEC.fieldOf("filter").forGetter(SealEffectSensor::filter),
					MoVariable.CODEC.fieldOf("output").forGetter(SealEffectSensor::output)
			).apply(inst, SealEffectSensor::new)
	);
}