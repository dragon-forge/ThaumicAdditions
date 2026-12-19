package dev.zeith.thaumadds.content.item;

import dev.zeith.thaumadds.ThaumicAdditions;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class ItemSealTome
		extends Item
{
	public ItemSealTome(Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		if(pLevel.isClientSide())
			ThaumicAdditions.PROXY.openSealTome(pLevel);
		return InteractionResultHolder.sidedSuccess(pPlayer.getItemInHand(pUsedHand), pLevel.isClientSide());
	}
}