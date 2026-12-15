package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.RegistriesTA;

public interface ISealEffect
{
	Codec<ISealEffect> CODEC = Codec.lazyInitialized(() -> RegistriesTA.SEAL_EFFECT_TYPES.byNameCodec().dispatch("type", ISealEffect::type, ISealEffectType::codec));
	
	ISealEffectType type();
	
	ISealEffectInstance createInstance(ISealEntity seal);
}