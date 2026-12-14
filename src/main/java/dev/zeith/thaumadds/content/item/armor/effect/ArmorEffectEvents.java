package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.init.ArmorEffectsTA;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

import static dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffectManager.*;

@EventBusSubscriber
public class ArmorEffectEvents
{
	@SubscribeEvent
	public static void onJump(LivingEvent.LivingJumpEvent e)
	{
		var ent = e.getEntity();
		forEachActive(ent, ArmorEffectJumpBoost.class, bst -> bst.addJumpBoost(ent));
	}
	
	@SubscribeEvent
	public static void onServerTick(PlayerTickEvent.Post event)
	{
		if(event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0 && isWearingAll(player, ArmorEffectsTA.MITHMINITE_DEBUFF_NEUTRALIZER))
		{
			for(var instance : new ArrayList<>(player.getActiveEffects()))
				if(instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
					player.removeEffect(instance.getEffect());
		}
	}
	
	@SubscribeEvent
	public static void onPickupXp(PlayerXpEvent.PickupXp e)
	{
		var player = e.getEntity();
		if(!isWearingAny(player, ArmorEffectsTA.MENDING)) return;
		
		var orb = e.getOrb();
		int xp = orb.getValue();
		for(var slot : List.of(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND))
		{
			var stack = player.getItemBySlot(slot);
			if(stack.isDamageableItem() && stack.isDamaged())
			{
				int damage = stack.getDamageValue();
				if(damage > 0)
				{
					int newDamage = Math.max(0, damage - xp);
					stack.setDamageValue(newDamage);
					int reduced = damage - newDamage;
					orb.value -= reduced;
				}
			}
		}
	}
	
	@SubscribeEvent
	public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent e)
	{
		if(e.getEntity() instanceof LivingEntity ent && !ent.isShiftKeyDown() && isWearingAny(ent, ArmorEffectsTA.FARMLAND_CARE))
			e.setCanceled(true);
	}
	
	@SubscribeEvent
	public static void onFireDamage(LivingIncomingDamageEvent e)
	{
		var entity = e.getEntity();
		if(e.getSource().is(DamageTypeTags.IS_FIRE) && isWearingAny(entity, ArmorEffectsTA.FIRE_PROTECTION))
		{
			e.setCanceled(true);
			
			if(entity.isOnFire())
			{
				entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false, false));
				entity.clearFire();
			}
		}
	}
	
	@SubscribeEvent
	public static void onFall(LivingFallEvent e)
	{
		if(e.getEntity() instanceof LivingEntity ent && isWearingAny(ent, ArmorEffectsTA.FALL_PROTECTION))
			e.setDistance(0.0F);
	}
	
	@EventBusSubscriber(Dist.CLIENT)
	public static class ClientEvents
	{
		@SubscribeEvent
		public static void computeFov(ComputeFovModifierEvent e)
		{
			if(isWearingAny(e.getPlayer(), ArmorEffectsTA.NEGATE_FOV_CHANGES))
				e.setNewFovModifier(1.0F);
		}
	}
}