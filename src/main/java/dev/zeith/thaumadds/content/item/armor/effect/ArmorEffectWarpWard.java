package dev.zeith.thaumadds.content.item.armor.effect;

import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import dev.zeith.thaumadds.content.item.ItemFragnantPendant;
import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import dev.zeith.thaumadds.util.ThaumicHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ArmorEffectWarpWard
		extends ArmorEffect
{
	@Override
	public void onArmorTick(LivingEntity entity, ItemStack armorStack)
	{
		if(entity.tickCount % 40 == 0
				&& entity instanceof ServerPlayer player
				&& !entity.hasEffect(TTMobEffects.WARP_WARD)
				&& (entity.hasInfiniteMaterials() || ItemFragnantPendant.ODOUR_POWDER.canConsume(player.getInventory()))
		)
		{
			if(entity.getRandom().nextBoolean() && !entity.hasInfiniteMaterials())
				ItemFragnantPendant.ODOUR_POWDER.consume(player.getInventory());
			ThaumicHelper.applyWarpWard(player, false);
		}
	}
}