package dev.zeith.thaumadds.api.item;

import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IBeheadingWeaponItem
{
	boolean shouldDropHead(LivingEntity entity, DamageSource damage, RandomSource random, ItemStack stack);
}