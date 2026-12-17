package dev.zeith.thaumadds.api.seal.effect;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.RegistriesTA;
import dev.zeith.thaumadds.util.MoExpression;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public interface ISealEffect<I extends SealEffectInstance<?>>
{
	MapCodec<Integer> COOLDOWN = Codec.intRange(0, 72000).optionalFieldOf("cooldown", 20);
	MapCodec<Integer> INTERVAL = Codec.intRange(1, 72000).optionalFieldOf("interval", 20);
	MapCodec<MoExpression> ON_WORK = MoExpression.CODEC.optionalFieldOf("on_work", MoExpression.ZERO);
	
	Codec<ISealEffect<?>> CODEC = Codec.lazyInitialized(() -> RegistriesTA.SEAL_EFFECT_TYPES.byNameCodec().dispatch("type", ISealEffect::type, SealEffectType::codec));
	Codec<Map<SealEffectType<?, ?>, ISealEffect<?>>> EFFECT_MAP_CODEC = Codec
			.of(ISealEffect::encodeEffects, ISealEffect::decodeEffects)
			.validate(effects ->
			{
				for(var entry : effects.entrySet())
					if(entry.getKey() != entry.getValue().type())
						return DataResult.error(() -> "Seal effect map key does not match effect type: " + entry.getKey());
				return DataResult.success(effects);
			});
	
	SealEffectType<?, I> type();
	
	I createInstance(ISealEntity seal);
	
	static <T> DataResult<T> encodeEffects(Map<SealEffectType<?, ?>, ISealEffect<?>> value, DynamicOps<T> ops, T prefix)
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
	static <T> DataResult<T> encodeEffect(SealEffectType type, ISealEffect effect, DynamicOps<T> ops)
	{
		return ((Codec) type.codec().codec()).encodeStart(ops, effect);
	}
	
	static <T> DataResult<Pair<Map<SealEffectType<?, ?>, ISealEffect<?>>, T>> decodeEffects(DynamicOps<T> ops, T input)
	{
		return ops.getMap(input).flatMap(map ->
		{
			ImmutableMap.Builder<SealEffectType<?, ?>, ISealEffect<?>> effects = ImmutableMap.builder();
			for(Pair<T, T> entry : map.entries().toList())
			{
				var key = ResourceLocation.CODEC.parse(ops, entry.getFirst());
				if(key.error().isPresent()) return DataResult.error(() -> key.error().orElseThrow().message());
				
				SealEffectType<?, ?> type = RegistriesTA.SEAL_EFFECT_TYPES.get(key.result().orElseThrow());
				if(type == null) return DataResult.error(() -> "Unknown seal effect type: " + key.result().orElseThrow());
				
				var effect = type.codec().codec().parse(ops, entry.getSecond());
				if(effect.error().isPresent()) return DataResult.error(() -> effect.error().orElseThrow().message());
				
				effects.put(type, effect.result().orElseThrow());
			}
			return DataResult.success(Pair.of(effects.build(), input));
		});
	}
}