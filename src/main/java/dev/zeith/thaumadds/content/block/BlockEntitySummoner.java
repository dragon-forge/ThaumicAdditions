package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.content.tile.TileEntitySummoner;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;

public class BlockEntitySummoner
		extends Block
		implements EntityBlock
{
	public BlockEntitySummoner(Properties props)
	{
		super(props.requiresCorrectToolForDrops().noOcclusion().dynamicShape());
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON, this);
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult)
	{
		if(pStack.is(ItemsTA.ENTITY_CELL) && pLevel.getBlockEntity(pPos) instanceof TileEntitySummoner summoner)
		{
			if(!pLevel.isClientSide())
			{
				var tileEnt = summoner.getEntity();
				var itemEnt = pStack.get(DataComponentsTA.CAPTURED_ENTITY);
				
				boolean transfer = false;
				
				AspectList list;
				if(tileEnt != null && itemEnt == null && summoner.setEntity(null))
				{
					pStack.set(DataComponentsTA.CAPTURED_ENTITY, tileEnt);
					transfer = true;
				} else if(tileEnt == null && itemEnt != null && summoner.setEntity(itemEnt))
				{
					pStack.remove(DataComponentsTA.CAPTURED_ENTITY);
					transfer = true;
				}
				
				pLevel.playSound(null, pPos.getX(), pPos.getY(), pPos.getZ(), transfer ? TTSounds.POOF.get() : TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
			}
			
			return ItemInteractionResult.sidedSuccess(pLevel.isClientSide());
		}
		
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	
	@Override
	protected float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos)
	{
		return 1.0F;
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.ENTITY_SUMMONER.create(pPos, pState);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.normalizedTicker(pLevel);
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(pLevel.getBlockEntity(pPos) instanceof TileEntitySummoner sum && sum.getEntity() != null)
		{
			var e = sum.getEntity().create(pLevel, false);
			if(e != null)
			{
				e.moveTo(Vec3.atBottomCenterOf(pPos));
				pLevel.addFreshEntity(e);
			}
			sum.setEntity(null);
		}
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
}