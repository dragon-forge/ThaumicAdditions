package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.init.ContainerTypesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.tags.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.zeith.hammerlib.api.blocks.IBlockItemRegisterListener;
import org.zeith.hammerlib.core.adapter.*;

public class BlockVoidAnvil
		extends AnvilBlock
		implements IBlockItemRegisterListener
{
	public BlockVoidAnvil(Properties pProperties)
	{
		super(pProperties);
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON, this);
		TagAdapter.bind(BlockTags.ANVIL, this);
	}
	
	@Override
	public void onItemPostRegistered(Item item, ResourceLocation id)
	{
		TagAdapter.bind(ItemTags.ANVIL, item);
	}
	
	@Override
	protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHitResult)
	{
		if(pLevel.isClientSide)
		{
			return InteractionResult.SUCCESS;
		} else
		{
			ContainerTypesTA.VOID_ANVIL.open(pPlayer, CONTAINER_TITLE, pPos);
			pPlayer.awardStat(Stats.INTERACT_WITH_ANVIL);
			return InteractionResult.CONSUME;
		}
	}
}