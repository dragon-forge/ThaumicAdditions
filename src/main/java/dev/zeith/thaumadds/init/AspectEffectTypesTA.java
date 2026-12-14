package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.aspect.effect.AspectEffectType;
import dev.zeith.thaumadds.content.aspect.effect.*;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface AspectEffectTypesTA
{
	@RegistryName("potion")
	AspectEffectType POTION = AspectEffectType.of(AspectEffectPotion.CODEC);
	
	@RegistryName("heal")
	AspectEffectType HEAL = AspectEffectType.of(AspectEffectHeal.CODEC);
	
	@RegistryName("hurt")
	AspectEffectType HURT = AspectEffectType.of(AspectEffectHurt.CODEC);
	
	@RegistryName("warp")
	AspectEffectType WARP = AspectEffectType.of(AspectEffectWarp.CODEC);
	
	@RegistryName("aspects")
	AspectEffectType ASPECTS = AspectEffectType.of(AspectEffectGiveAspects.CODEC);
	
	@RegistryName("composite")
	AspectEffectType COMPOSITE = AspectEffectType.of(AspectEffectComposite.CODEC);
}