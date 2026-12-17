package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.zeith.hammerlib.api.proxy.IProxy;

import java.util.Optional;
import java.util.function.BiFunction;

public abstract class SealEffectType<EFFECT, I extends SealEffectInstance<EFFECT>>
{
	public static final ResourceKey<Registry<SealEffectType<?, ?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_effect_types"));
	
	private Optional<IClientSealRenderer<I>> renderer;
	
	public abstract MapCodec<EFFECT> codec();
	
	public abstract I createInstance(ISealEntity seal, EFFECT effect);
	
	protected IClientSealRenderer<I> createRenderer()
	{
		return null;
	}
	
	public final IClientSealRenderer<I> getRenderer()
	{
		if(this.renderer == null)
			this.renderer = Optional.ofNullable(IProxy.createSided(() -> this::createRenderer, () -> () -> null));
		return renderer.orElse(null);
	}
	
	public static <EFFECT, I extends SealEffectInstance<EFFECT>> SealEffectType<EFFECT, I> simple(MapCodec<EFFECT> codec, BiFunction<ISealEntity, EFFECT, I> factory)
	{
		return new SealEffectType<>()
		{
			@Override
			public MapCodec<EFFECT> codec()
			{
				return codec;
			}
			
			@Override
			public I createInstance(ISealEntity seal, EFFECT effect)
			{
				return factory.apply(seal, effect);
			}
		};
	}
}