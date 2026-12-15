package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.zeith.hammerlib.api.proxy.IProxy;

import java.util.Optional;

public abstract class SealEffectType<E extends ISealEffect<I>, I extends SealEffectInstance<?>>
{
	public static final ResourceKey<Registry<SealEffectType<?, ?>>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_effect_types"));
	
	private Optional<IClientSealRenderer<I>> renderer;
	
	public abstract MapCodec<E> codec();
	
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
	
	public static <E extends ISealEffect<I>, I extends SealEffectInstance<E>> SealEffectType<E, I> simple(MapCodec<E> codec)
	{
		return new SealEffectType<>()
		{
			@Override
			public MapCodec<E> codec()
			{
				return codec;
			}
		};
	}
}