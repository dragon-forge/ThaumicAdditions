package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ArmorEffectJumpBoost
		extends ArmorEffect
{
	protected final double jumpBoost;
	
	public ArmorEffectJumpBoost(double jumpBoost)
	{
		this.jumpBoost = jumpBoost;
	}
	
	public void addJumpBoost(LivingEntity entity)
	{
		entity.addDeltaMovement(new Vec3(0.0, 0.275, 0.0));
	}
}