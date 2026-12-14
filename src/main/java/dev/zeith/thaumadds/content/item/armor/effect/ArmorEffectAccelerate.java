package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class ArmorEffectAccelerate
		extends ArmorEffect
{
	protected final float airBonus, groundBonus, waterBonus;
	
	public ArmorEffectAccelerate(float airBonus, float groundBonus, float waterBonus)
	{
		this.airBonus = airBonus;
		this.groundBonus = groundBonus;
		this.waterBonus = waterBonus;
	}
	
	public ArmorEffectAccelerate(float groundBonus)
	{
		this(groundBonus / 2.0F, groundBonus, groundBonus / 2.0F);
	}
	
	@Override
	public void onArmorTick(LivingEntity entity, ItemStack armorStack)
	{
		if(!entity.isPassenger() && !isFlying(entity) && (entity.xxa != 0.0F || entity.zza != 0.0F))
		{
			float boost = entity.isUnderWater() ? waterBonus : entity.onGround() ? groundBonus: airBonus;
			entity.moveRelative(boost, new Vec3(entity.xxa, 0.0, entity.zza));
		}
	}
	
	public static boolean isFlying(LivingEntity entity)
	{
		return entity instanceof Player p && p.getAbilities().flying;
	}
}