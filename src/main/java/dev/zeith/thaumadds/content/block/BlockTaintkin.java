package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.init.BlocksTA;
import net.minecraft.core.*;
import net.minecraft.sounds.*;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.ItemAbilities;

public class BlockTaintkin
		extends Block
{
	public BlockTaintkin(Properties properties)
	{
		super(properties);
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		if(!stack.canPerformAction(ItemAbilities.SHEARS_CARVE))
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		
		if(!level.isClientSide())
		{
			var facing = hit.getDirection();
			facing = facing.getAxis() == Direction.Axis.Y ? player.getDirection().getOpposite() : facing;
			
			level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.setBlock(pos, BlocksTA.TAINTKIN_CARVED.defaultBlockState().setValue(BlockTaintkinCarved.FACING, facing), 11);
			
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
			level.gameEvent(player, GameEvent.SHEAR, pos);
			player.awardStat(Stats.ITEM_USED.get(Items.SHEARS));
		}
		
		return ItemInteractionResult.sidedSuccess(level.isClientSide());
	}
}