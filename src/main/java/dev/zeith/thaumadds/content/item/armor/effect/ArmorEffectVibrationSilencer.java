package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.api.event.VibrationEvent;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.zeith.hammerlib.api.fml.IRegisterListener;

public class ArmorEffectVibrationSilencer
		extends ArmorEffect
		implements IRegisterListener
{
	public final float multiplier;
	
	public ArmorEffectVibrationSilencer(float multiplier)
	{
		this.multiplier = multiplier;
		NeoForge.EVENT_BUS.register(this);
	}
	
	@SubscribeEvent
	public void onVibration(VibrationEvent e)
	{
		if(e.getInfo().entity() instanceof LivingEntity le)
		{
			double distance = e.getInfo().distance();
			if(ArmorEffectManager.isWearingAny(le, this) && e.getUser().getListenerRadius() * multiplier < distance)
			{
				e.getData().setCurrentVibration(null);
				e.setCanceled(true);
			}
		}
	}
}