package dev.zeith.thaumadds.content.item.belt;

import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

public class ItemBeltStriding
		extends ItemBeltBase
{
	public static final int MAX_CHARGE = 240;
	
	public ItemBeltStriding()
	{
		super(Rarity.RARE, MAX_CHARGE, 0.1F, 1.0F);
	}
	@Override
	public float updateFallDistance(LivingEntity player, ItemStack belt, float fallDistance)
	{
		if(RechargeAccess.storedVis(belt) <= 0) return fallDistance;
		return fallDistance < 12 ? fallDistance / 4.0F : fallDistance * 0.75F;
	}
}