package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.ThaumicAdditions;
import net.minecraft.sounds.SoundSource;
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
		{
			ThaumicAdditions.PROXY.openSealTome(pLevel, null);
			pLevel.playSound(pPlayer, pPlayer.blockPosition(), TTSounds.PAGE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return InteractionResultHolder.sidedSuccess(pPlayer.getItemInHand(pUsedHand), pLevel.isClientSide());
	}
}