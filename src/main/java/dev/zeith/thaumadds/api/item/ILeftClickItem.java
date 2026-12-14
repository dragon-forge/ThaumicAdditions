package dev.zeith.thaumadds.api.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface ILeftClickItem
{
	void onLeftClick(ItemStack stack, ServerPlayer player, boolean isDown);
}