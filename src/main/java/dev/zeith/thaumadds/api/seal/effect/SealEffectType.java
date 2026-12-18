package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.serialization.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.zeith.hammerlib.api.proxy.IProxy;

import java.util.Optional;
import java.util.function.BiFunction;

public abstract class SealEffectType<EFFECT>
{
	public static final ResourceKey<Registry<SealEffectType<?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_effect_types"));
	
	private Optional<IClientSealRenderer<?>> renderer;
	
	public abstract MapCodec<EFFECT> codec();
	
	public abstract SealEffectInstance<EFFECT> createInstance(ISealEntity seal, EFFECT effect);
	
	protected IClientSealRenderer<?> createRenderer()
	{
		return null;
	}
	
	public final IClientSealRenderer<?> getRenderer()
	{
		if(this.renderer == null)
			this.renderer = Optional.ofNullable(IProxy.createSided(() -> this::createRenderer, () -> () -> null));
		return renderer.orElse(null);
	}
	
	public <T> DataResult<SealEffectHolder<?>> decodeEntry(DynamicOps<T> ops, T value)
	{
		return codec().compressedDecode(ops, value).map(effect -> new SealEffectHolder<>(this, effect));
	}
	
	@Override
	public String toString()
	{
		return getClass().getSimpleName() + "{" + RegistriesTA.SEAL_EFFECT_TYPES.getKey(this) + "}";
	}
	
	public static <EFFECT> SealEffectType<EFFECT> simple(MapCodec<EFFECT> codec, BiFunction<ISealEntity, EFFECT, ? extends SealEffectInstance<EFFECT>> factory)
	{
		return new SealEffectType<>()
		{
			@Override
			public MapCodec<EFFECT> codec()
			{
				return codec;
			}
			
			@Override
			public SealEffectInstance<EFFECT> createInstance(ISealEntity seal, EFFECT effect)
			{
				return factory.apply(seal, effect);
			}
		};
	}
}