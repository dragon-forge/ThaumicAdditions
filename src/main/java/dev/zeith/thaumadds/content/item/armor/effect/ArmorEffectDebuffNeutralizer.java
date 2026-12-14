package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

public class ArmorEffectDebuffNeutralizer
		extends ArmorEffect
{
	@Override
	public MutableComponent getName(Player player, boolean enabled)
	{
		return super.getName(player, enabled && ArmorEffectManager.isWearingAll(player, this));
	}
}