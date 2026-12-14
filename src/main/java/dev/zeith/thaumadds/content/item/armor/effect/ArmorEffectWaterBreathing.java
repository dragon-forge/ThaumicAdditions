package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ArmorEffectWaterBreathing
		extends ArmorEffect
{
	@Override
	public void onArmorTick(LivingEntity entity, ItemStack armorStack)
	{
		if(entity.tickCount % 10 != 0 || entity.level().isClientSide()) return;
		
		if(entity.isUnderWater())
			entity.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 40, 0, true, false, false));
		else
			entity.removeEffect(MobEffects.WATER_BREATHING);
	}
	
	@Override
	public void onEffectDisabled(Player player, ItemStack armorStack)
	{
		super.onEffectDisabled(player, armorStack);
		if(player instanceof ServerPlayer)
			player.removeEffect(MobEffects.WATER_BREATHING);
	}
}