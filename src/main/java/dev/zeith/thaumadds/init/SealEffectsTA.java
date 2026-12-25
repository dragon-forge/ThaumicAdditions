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
	SealEffectType<SealEffectTillSoil> TILL_SOIL = SealEffectType.simple(SealEffectTillSoil.CODEC, SealInstTillSoil::new);
	
	@RegistryName("hydrate_soil")
	SealEffectType<SealEffectHydrateSoil> HYDRATE_SOIL = SealEffectType.simple(SealEffectHydrateSoil.CODEC, SealInstHydrateSoil::new);
	
	@RegistryName("portal")
	PortalSealEffectType PORTAL = new PortalSealEffectType();
	
	@RegistryName("fertilize_crops")
	SealEffectType<SealEffectFertilizeCrops> FERTILIZE_CROPS = SealEffectType.simple(SealEffectFertilizeCrops.CODEC, SealInstFertilizeCrops::new);
	
	@RegistryName("harvest_crops")
	SealEffectType<SealEffectHarvestCrops> HARVEST_CROPS = SealEffectType.simple(SealEffectHarvestCrops.CODEC, SealInstHarvestCrops::new);
	
	@RegistryName("place")
	SealEffectType<SealEffectPlace> PLACE = SealEffectType.simple(SealEffectPlace.CODEC, SealInstPlace::new);
	
	@RegistryName("pickup_items")
	SealEffectType<SealEffectPickup> PICKUP_ITEMS = SealEffectType.simple(SealEffectPickup.CODEC, SealInstPickup::new);
	
	@RegistryName("modify_aura")
	SealEffectType<SealEffectModifyAura> MODIFY_AURA = SealEffectType.simple(SealEffectModifyAura.CODEC, SealInstModifyAura::new);
	
	@RegistryName("molang")
	SealEffectType<SealEffectMoLang> MOLANG = SealEffectType.simple(SealEffectMoLang.CODEC, SealInstMoLang::new);
	
	@RegistryName("redstone")
	SealEffectType<SealEffectRedstone> REDSTONE = SealEffectType.simple(SealEffectRedstone.CODEC, SealInstRedstoneSignal::new);
	
	@RegistryName("tick_boost")
	SealEffectType<SealEffectTickBoost> TICK_BOOST = SealEffectType.simple(SealEffectTickBoost.CODEC, SealInstTickBoost::new);
	
	@RegistryName("sensor")
	SealEffectType<SealEffectSensor> SENSOR = SealEffectType.simple(SealEffectSensor.CODEC, SealInstSensor::new);
	
	@RegistryName("wisp")
	SealEffectType<SealEffectWisp> WISP = SealEffectType.simple(SealEffectWisp.CODEC, SealInstWisp::new);
	
	@RegistryName("heal")
	SealEffectType<SealEffectHeal> HEAL = SealEffectType.simple(SealEffectHeal.CODEC, SealInstHeal::new);
	
	@RegistryName("mob_effect")
	SealEffectType<SealEffectMobEffect> MOB_EFFECT = SealEffectType.simple(SealEffectMobEffect.CODEC, SealInstMobEffect::new);
	
	@RegistryName("burn")
	SealEffectType<SealEffectBurn> BURN = SealEffectType.simple(SealEffectBurn.CODEC, SealInstBurn::new);
}