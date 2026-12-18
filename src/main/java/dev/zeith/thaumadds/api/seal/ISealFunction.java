package dev.zeith.thaumadds.api.seal;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.effect.funcs.IWrappedFunction;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.core.Registry;
import net.minecraft.resources.*;

@FunctionalInterface
public interface ISealFunction
{
	ResourceKey<Registry<ISealFunction>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seal_functions"));
	
	IWrappedFunction function(ISealEntity seal);
	
	default String molangName()
	{
		ResourceLocation key = RegistriesTA.SEAL_FUNCTIONS.getKey(this);
		if(key == null) return null;
		if(key.getNamespace().equalsIgnoreCase(InfoTA.MOD_ID)) return "seal." + key.getPath();
		return key.toLanguageKey("seal");
	}
}