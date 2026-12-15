package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.seal.effect.SealEffectType;
import dev.zeith.thaumadds.content.seal.PortalSealEffectType;
import dev.zeith.thaumadds.content.seal.effects.*;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface SealEffectsTA
{
	@RegistryName("till_soil")
	SealEffectType<SealEffectTillSoil.SealEffectTillSoilConfigured, SealEffectTillSoil> TILL_SOIL = SealEffectType.simple(SealEffectTillSoil.SealEffectTillSoilConfigured.CODEC);
	
	@RegistryName("hydrate_soil")
	SealEffectType<SealEffectHydrateSoil.SealEffectHydrateSoilConfigured, SealEffectHydrateSoil> HYDRATE_SOIL = SealEffectType.simple(SealEffectHydrateSoil.SealEffectHydrateSoilConfigured.CODEC);
	
	@RegistryName("portal")
	PortalSealEffectType PORTAL = new PortalSealEffectType();
}