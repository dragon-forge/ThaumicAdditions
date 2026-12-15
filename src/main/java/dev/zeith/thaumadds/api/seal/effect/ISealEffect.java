package dev.zeith.thaumadds.api.seal.effect;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public interface ISealEffect
{
	Codec<ISealEffect> CODEC = Codec.lazyInitialized(() -> RegistriesTA.SEAL_EFFECT_TYPES.byNameCodec().dispatch("type", ISealEffect::type, ISealEffectType::codec));
	Codec<Map<ISealEffectType, ISealEffect>> EFFECT_MAP_CODEC = Codec
			.of(ISealEffect::encodeEffects, ISealEffect::decodeEffects)
			.validate(effects ->
			{
				for(var entry : effects.entrySet())
					if(entry.getKey() != entry.getValue().type())
						return DataResult.error(() -> "Seal effect map key does not match effect type: " + entry.getKey());
				return DataResult.success(effects);
			});
	
	ISealEffectType type();
	
	ISealEffectInstance createInstance(ISealEntity seal);
	
	static <T> DataResult<T> encodeEffects(Map<ISealEffectType, ISealEffect> value, DynamicOps<T> ops, T prefix)
	{
		var builder = ops.mapBuilder();
		for(var entry : value.entrySet())
		{
			ResourceLocation id = RegistriesTA.SEAL_EFFECT_TYPES.getKey(entry.getKey());
			if(id == null) return DataResult.error(() -> "Unregistered seal effect type: " + entry.getKey());
			builder.add(ResourceLocation.CODEC.encodeStart(ops, id), encodeEffect(entry.getKey(), entry.getValue(), ops));
		}
		return builder.build(prefix);
	}
	
	@SuppressWarnings({"rawtypes", "unchecked"})
	static <T> DataResult<T> encodeEffect(ISealEffectType type, ISealEffect effect, DynamicOps<T> ops)
	{
		return ((Codec) type.codec().codec()).encodeStart(ops, effect);
	}
	
	static <T> DataResult<Pair<Map<ISealEffectType, ISealEffect>, T>> decodeEffects(DynamicOps<T> ops, T input)
	{
		return ops.getMap(input).flatMap(map ->
		{
			ImmutableMap.Builder<ISealEffectType, ISealEffect> effects = ImmutableMap.builder();
			for(Pair<T, T> entry : map.entries().toList())
			{
				var key = ResourceLocation.CODEC.parse(ops, entry.getFirst());
				if(key.error().isPresent()) return DataResult.error(() -> key.error().orElseThrow().message());
				
				ISealEffectType type = RegistriesTA.SEAL_EFFECT_TYPES.get(key.result().orElseThrow());
				if(type == null) return DataResult.error(() -> "Unknown seal effect type: " + key.result().orElseThrow());
				
				var effect = type.codec().codec().parse(ops, entry.getSecond());
				if(effect.error().isPresent()) return DataResult.error(() -> effect.error().orElseThrow().message());
				
				effects.put(type, effect.result().orElseThrow());
			}
			return DataResult.success(Pair.of(effects.build(), input));
		});
	}
}