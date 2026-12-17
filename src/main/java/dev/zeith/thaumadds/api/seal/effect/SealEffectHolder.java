package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.RegistriesTA;

import java.util.*;
import java.util.stream.Stream;

public record SealEffectHolder<EFFECT, I extends SealEffectInstance<EFFECT>>(SealEffectType<EFFECT, I> type, EFFECT effect)
{
	public static final Codec<SealEffectType<?, ?>> EFFECT_TYPE_CODEC = Codec.lazyInitialized(RegistriesTA.SEAL_EFFECT_TYPES::byNameCodec);
	
	@SuppressWarnings({"rawtypes", "unchecked"})
	public static final MapCodec<Map<SealEffectType<?, ?>, SealEffectHolder<?, ?>>> EFFECT_MAP_CODEC = new MapCodec<>()
	{
		@Override
		public <T> Stream<T> keys(DynamicOps<T> ops)
		{
			return Stream.empty();
		}
		
		@Override
		public <T> DataResult<Map<SealEffectType<?, ?>, SealEffectHolder<?, ?>>> decode(DynamicOps<T> ops, MapLike<T> input)
		{
			Map<SealEffectType<?, ?>, SealEffectHolder<?, ?>> result = new LinkedHashMap<>();
			List<String> errors = new ArrayList<>();
			
			for(var entry : input.entries().toList())
			{
				DataResult<?> res = EFFECT_TYPE_CODEC
						.decode(ops, entry.getFirst()).map(Pair::getFirst)
						.flatMap(type -> (DataResult) type.codec()
						                                  .compressedDecode(ops, entry.getSecond())
						                                  .map(eff -> new SealEffectHolder(type, eff)));
				if(res.result().isPresent())
				{
					var holder = (SealEffectHolder<?, ?>) res.getOrThrow();
					result.put(holder.type(), holder);
				} else
					errors.add("Failed to decode seal effect " + entry.getFirst() + ": " + res.error());
			}
			
			return errors.isEmpty() ? DataResult.success(result) : DataResult.error(() -> String.join("; ", errors));
		}
		
		@Override
		public <T> RecordBuilder<T> encode(Map<SealEffectType<?, ?>, SealEffectHolder<?, ?>> input, DynamicOps<T> ops, RecordBuilder<T> prefix)
		{
			for(var entry : input.entrySet())
				prefix.add(
						EFFECT_TYPE_CODEC.encodeStart(ops, entry.getKey()),
						new MapCodec.MapCodecCodec<>((MapCodec<Object>) entry.getValue().type().codec())
								.encodeStart(ops, entry.getValue().effect())
				);
			return prefix;
		}
		
		@Override
		public String toString()
		{
			return "SealEffectHolder.EFFECT_MAP_CODEC";
		}
	};
	
	public SealEffectInstance<EFFECT> createInstance(ISealEntity seal)
	{
		return type.createInstance(seal, effect);
	}
}