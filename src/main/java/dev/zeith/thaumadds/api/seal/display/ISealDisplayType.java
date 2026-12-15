package dev.zeith.thaumadds.api.seal.display;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public interface ISealDisplayType
{
	ResourceKey<Registry<ISealDisplayType>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_display_types"));
	
	MapCodec<? extends ISealDisplay> codec();
}