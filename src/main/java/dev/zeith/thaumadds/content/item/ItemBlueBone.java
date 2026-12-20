package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.content.entity.EntityBlueWolf;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

public class ItemBlueBone
		extends Item
{
	public ItemBlueBone(Properties props)
	{
		super(props);
	}
	
	@Override
	public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand)
	{
		if(target instanceof Wolf wolf && !(target instanceof EntityBlueWolf) && !wolf.isTame() && !wolf.isNoAi())
		{
			player.swing(hand);
			
			if(!target.level().isClientSide())
			{
				EntityBlueWolf.transform(wolf);
				stack.shrink(1);
			}
			
			player.level().playSound(
					player,
					wolf.blockPosition(),
					TTSounds.DUST.get(),
					SoundSource.PLAYERS,
					0.33F,
					1.0F + (float) player.level().getRandom().nextGaussian() * 0.05F
			);
			return InteractionResult.CONSUME;
		}
		
		return InteractionResult.PASS;
	}
}