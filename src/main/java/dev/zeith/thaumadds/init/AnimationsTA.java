package dev.zeith.thaumadds.init;

import org.zeith.hammeranims.api.animation.IAnimationContainer;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface AnimationsTA
{
	@RegistryName("chester")
	IAnimationContainer CHESTER = IAnimationContainer.create();
	
	@RegistryName("essentia_combiner")
	IAnimationContainer ESSENTIA_COMBINER = IAnimationContainer.create();
	
	@RegistryName("aura_charger")
	IAnimationContainer AURA_CHARGER = IAnimationContainer.create();
	
	@RegistryName("crystal_crusher")
	IAnimationContainer CRYSTAL_CRUSHER = IAnimationContainer.create();
	
	@RegistryName("crystal_bore")
	IAnimationContainer CRYSTAL_BORE = IAnimationContainer.create();
	
	@RegistryName("mithminite_scythe")
	IAnimationContainer MITHMINITE_SCYTHE = IAnimationContainer.create();
}