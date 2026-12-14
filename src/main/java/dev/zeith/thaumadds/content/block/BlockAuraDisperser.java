package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileAuraDisperser;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.*;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.java.Cast;

public class BlockAuraDisperser
		extends BaseEntityBlock
{
	public static final MapCodec<BlockAuraDisperser> CODEC = simpleCodec(BlockAuraDisperser::new);
	
	public BlockAuraDisperser(Properties props)
	{
		super(props);
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.STONE, this);
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.FACING);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		var dir = pContext.getNearestLookingDirection().getOpposite();
		return defaultBlockState().setValue(BlockStateProperties.FACING, pContext.getPlayer() != null && pContext.getPlayer().isShiftKeyDown() ? dir.getOpposite() : dir);
	}
	
	@Override
	protected BlockState rotate(BlockState pState, Rotation pRot)
	{
		return pState.setValue(BlockStateProperties.FACING, pRot.rotate(pState.getValue(BlockStateProperties.FACING)));
	}
	
	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult ray)
	{
		if(world.isClientSide()) return InteractionResult.SUCCESS;
		
		ContainerAPI.openContainerTile(player, Cast.cast(world.getBlockEntity(pos), TileAuraDisperser.class));
		return InteractionResult.CONSUME;
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof TileAuraDisperser t)
			t.dropContents(pLevel);
		
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.AURA_DISPERSER.create(pPos, pState);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.ticker(pLevel);
	}
}