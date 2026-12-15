package dev.zeith.thaumadds.api.seal.effect;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface ISealEffectType
{
	ResourceKey<Registry<ISealEffectType>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_effect_types"));
	
	MapCodec<? extends ISealEffect> codec();
	
	static <T extends ISealEffect> ISealEffectType simple(MapCodec<T> codec)
	{
		return () -> codec;
	}
}