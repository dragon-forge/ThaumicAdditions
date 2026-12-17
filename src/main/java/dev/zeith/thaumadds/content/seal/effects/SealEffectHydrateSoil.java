package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.instances.SealInstHydrateSoil;
import dev.zeith.thaumadds.init.SealEffectsTA;

public record SealEffectHydrateSoil(int radius)
		implements ISealEffect<SealInstHydrateSoil>
{
	public static final MapCodec<SealEffectHydrateSoil> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHydrateSoil::radius)
			).apply(inst, SealEffectHydrateSoil::new)
	);
	
	@Override
	public SealEffectType<?, SealInstHydrateSoil> type()
	{
		return SealEffectsTA.HYDRATE_SOIL;
	}
	
	@Override
	public SealInstHydrateSoil createInstance(ISealEntity seal)
	{
		return new SealInstHydrateSoil(seal, this);
	}
}
