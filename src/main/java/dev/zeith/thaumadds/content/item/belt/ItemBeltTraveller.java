package dev.zeith.thaumadds.content.item.belt;

import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

public class ItemBeltTraveller
		extends ItemBeltBase
{
	public static final int MAX_CHARGE = 240;
	
	public ItemBeltTraveller()
	{
		super(Rarity.UNCOMMON, MAX_CHARGE, 0.05F, 0.35F);
	}
	
	@Override
	public float updateFallDistance(LivingEntity player, ItemStack belt, float fallDistance)
	{
		if(RechargeAccess.storedVis(belt) <= 0) return fallDistance;
		return fallDistance < 6 ? fallDistance / 2.0F : fallDistance * 0.875F;
	}
}