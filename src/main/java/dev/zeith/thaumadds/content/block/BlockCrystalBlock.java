package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import com.leclowndu93150.thaumaturge.api.infusion.AltarStabiliser;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.content.item.base.IAspectTypedItem;
import dev.zeith.thaumadds.content.tile.TileVisHolder;
import dev.zeith.thaumadds.init.TilesTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.ICustomBlockItem;
import org.zeith.hammerlib.api.items.ITabItem;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;

import java.util.*;

public class BlockCrystalBlock
		extends Block
		implements ICustomBlockItem, AltarStabiliser, EntityBlock, SimpleWaterloggedBlock, ITabItem
{
	public BlockCrystalBlock(Properties props)
	{
		super(props);
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.STONE, this);
		registerDefaultState(
				defaultBlockState()
						.setValue(BlockStateProperties.WATERLOGGED, false)
						.setValue(BlockStateProperties.FACING, Direction.NORTH)
		);
	}
	
	@Override
	protected VoxelShape getVisualShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return Shapes.empty();
	}
	
	@Override
	protected float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos)
	{
		return 1.0F;
	}
	
	@Override
	protected boolean propagatesSkylightDown(BlockState pState, BlockGetter pLevel, BlockPos pPos)
	{
		return true;
	}
	
	@Override
	protected List<ItemStack> getDrops(BlockState pState, LootParams.Builder pParams)
	{
		LootParams lootparams = pParams.withParameter(LootContextParams.BLOCK_STATE, pState).create(LootContextParamSets.BLOCK);
		if(lootparams.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileVisHolder tcb && tcb.aspect != null)
		{
			var it = new ItemStack(this);
			it.set(TTDataComponents.CRYSTAL_ASPECT, tcb.aspect.instance());
			return Collections.singletonList(it);
		}
		
		return List.of();
	}
	
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
	{
		if(level.getBlockEntity(pos) instanceof TileVisHolder tcb && tcb.aspect != null)
		{
			var it = new ItemStack(this);
			it.set(TTDataComponents.CRYSTAL_ASPECT, tcb.aspect.instance());
			return it;
		}
		return ItemStack.EMPTY;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.VIS_HOLDER.create(pPos, pState);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.FACING, BlockStateProperties.WATERLOGGED);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		LevelAccessor world = pContext.getLevel();
		BlockPos pos = pContext.getClickedPos();
		return this.defaultBlockState()
		           .setValue(BlockStateProperties.WATERLOGGED, world.getFluidState(pos).getType() == Fluids.WATER)
		           .setValue(BlockStateProperties.FACING, pContext.getClickedFace());
	}
	
	@Override
	protected BlockState updateShape(BlockState pState, Direction pFacing, BlockState pFacingState, LevelAccessor pLevel, BlockPos pCurrentPos, BlockPos pFacingPos)
	{
		if(pState.getValue(BlockStateProperties.WATERLOGGED))
		{
			pLevel.scheduleTick(pCurrentPos, Fluids.WATER, Fluids.WATER.getTickDelay(pLevel));
		}
		
		return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
	}
	
	@Override
	public BlockItem createBlockItem()
	{
		return new ItemCrystalBlock(this, new Item.Properties());
	}
	
	@Override
	public boolean stabilisesNow(Level level, BlockPos pos)
	{
		return true;
	}
	
	@Override
	public float pairValue(Level level, BlockPos pos)
	{
		return AltarStabiliser.super.pairValue(level, pos) * 1.5F;
	}
	
	@Override
	public CreativeModeTab getItemCategory()
	{
		return null;
	}
	
	public static class ItemCrystalBlock
			extends BlockItem
			implements IAspectTypedItem
	{
		public ItemCrystalBlock(Block pBlock, Properties pProperties)
		{
			super(pBlock, pProperties);
		}
		
		@Override
		public Component getName(ItemStack pStack)
		{
			var asp = AspectUtil.getCrystalAspect(pStack);
			if(asp == null) return super.getName(pStack);
			return Component.translatable(this.getDescriptionId(pStack), AspectComponents.name(asp.aspect()));
		}
	}
}
