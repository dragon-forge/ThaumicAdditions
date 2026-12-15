package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.seal.effect.ISealEffectType;
import dev.zeith.thaumadds.content.seal.effects.SealEffectTillSoil;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface SealEffectsTA
{
	@RegistryName("till_soil")
	ISealEffectType TILL_SOIL = ISealEffectType.simple(SealEffectTillSoil.SealEffectTillSoilConfigured.CODEC);
}