package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.seal.effect.SealEffectType;
import dev.zeith.thaumadds.content.seal.PortalSealEffectType;
import dev.zeith.thaumadds.content.seal.effects.*;
import dev.zeith.thaumadds.content.seal.instances.*;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface SealEffectsTA
{
	@RegistryName("till_soil")
	SealEffectType<SealEffectTillSoil, SealInstTillSoil> TILL_SOIL = SealEffectType.simple(SealEffectTillSoil.CODEC, SealInstTillSoil::new);
	
	@RegistryName("hydrate_soil")
	SealEffectType<SealEffectHydrateSoil, SealInstHydrateSoil> HYDRATE_SOIL = SealEffectType.simple(SealEffectHydrateSoil.CODEC, SealInstHydrateSoil::new);
	
	@RegistryName("portal")
	PortalSealEffectType PORTAL = new PortalSealEffectType();
	
	@RegistryName("fertilize_crops")
	SealEffectType<SealEffectFertilizeCrops, SealInstFertilizeCrops> FERTILIZE_CROPS = SealEffectType.simple(SealEffectFertilizeCrops.CODEC, SealInstFertilizeCrops::new);
	
	@RegistryName("harvest_crops")
	SealEffectType<SealEffectHarvestCrops, SealInstHarvestCrops> HARVEST_CROPS = SealEffectType.simple(SealEffectHarvestCrops.CODEC, SealInstHarvestCrops::new);
	
	@RegistryName("pickup_items")
	SealEffectType<SealEffectPickup, SealInstPickup> PICKUP_ITEMS = SealEffectType.simple(SealEffectPickup.CODEC, SealInstPickup::new);
	
	@RegistryName("modify_aura")
	SealEffectType<SealEffectModifyAura, SealInstModifyAura> MODIFY_AURA = SealEffectType.simple(SealEffectModifyAura.CODEC, SealInstModifyAura::new);
	
	@RegistryName("expression")
	SealEffectType<SealEffectMoLang, SealInstMoLang> MOLANG = SealEffectType.simple(SealEffectMoLang.CODEC, SealInstMoLang::new);
}