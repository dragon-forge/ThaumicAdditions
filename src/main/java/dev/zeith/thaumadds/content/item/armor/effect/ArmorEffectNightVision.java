package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ArmorEffectNightVision
		extends ArmorEffect
{
	@Override
	public void onArmorTick(LivingEntity entity, ItemStack armorStack)
	{
		if(entity.tickCount % 10 != 0) return;
		apply(entity);
	}
	
	@Override
	public void onEffectEnabled(Player player, ItemStack armorStack)
	{
		super.onEffectEnabled(player, armorStack);
		apply(player);
	}
	
	@Override
	public void onEffectDisabled(Player player, ItemStack armorStack)
	{
		super.onEffectDisabled(player, armorStack);
		if(player instanceof ServerPlayer)
			player.removeEffect(MobEffects.NIGHT_VISION);
	}
	
	public static void apply(LivingEntity entity)
	{
		if(!(entity.level() instanceof ServerLevel world)) return;
		if(world.getMaxLocalRawBrightness(entity.blockPosition()) < 7)
			entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 299, 0, true, false, false));
		else if(entity.hasEffect(MobEffects.NIGHT_VISION))
			entity.removeEffect(MobEffects.NIGHT_VISION);
	}
}