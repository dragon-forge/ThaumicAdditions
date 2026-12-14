package dev.zeith.thaumadds.api.aspect.effect;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public record AspectEffectType(MapCodec<? extends IAspectEffect> codec)
{
	public static final ResourceKey<Registry<AspectEffectType>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("aspect_effect_types"));
	
	public static <T extends IAspectEffect> AspectEffectType of(MapCodec<T> codec)
	{
		return new AspectEffectType(codec);
	}
}