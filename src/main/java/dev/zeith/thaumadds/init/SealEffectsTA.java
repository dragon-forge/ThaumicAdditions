package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.seal.effect.ISealEffectType;
import dev.zeith.thaumadds.content.seal.effects.*;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface SealEffectsTA
{
	@RegistryName("till_soil")
	ISealEffectType TILL_SOIL = ISealEffectType.simple(SealEffectTillSoil.SealEffectTillSoilConfigured.CODEC);
	
	@RegistryName("hydrate_soil")
	ISealEffectType HYDRATE_SOIL = ISealEffectType.simple(SealEffectHydrateSoil.SealEffectHydrateSoilConfigured.CODEC);
}