package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.zeith.hammerlib.api.fml.IRegisterListener;

public class ArmorEffectVampirism
		extends ArmorEffect
		implements IRegisterListener
{
	public final float multiplier;
	
	public ArmorEffectVampirism(float multiplier)
	{
		this.multiplier = multiplier;
		NeoForge.EVENT_BUS.register(this);
	}
	
	@SubscribeEvent
	public void onDamage(LivingDamageEvent.Post e)
	{
		var src = e.getSource();
		
		LivingEntity attacker = null;
		if(src.getDirectEntity() instanceof LivingEntity le) attacker = le;
		else if(src.getEntity() instanceof LivingEntity le) attacker = le;
		if(attacker == null) return;
		
		if(ArmorEffectManager.isWearingAny(attacker, this))
			attacker.heal(e.getNewDamage() * multiplier);
	}
}