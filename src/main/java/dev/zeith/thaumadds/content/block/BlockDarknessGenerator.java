package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.content.tile.TileDarknessGenerator;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.*;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.java.Cast;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

public class BlockDarknessGenerator
		extends Block
		implements EntityBlock
{
	protected static final VoxelShape SHAPE = Shapes.or(
			box(0, 0, 0, 16, 7, 16),
			box(6, 7, 6, 10, 8, 10),
			box(4, 8, 4, 12, 16, 12)
	);
	
	public BlockDarknessGenerator(Properties props)
	{
		super(props);
		registerDefaultState(defaultBlockState().setValue(ENABLED, false));
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON, this);
	}
	
	@Override
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult ray)
	{
		if(world.isClientSide()) return InteractionResult.SUCCESS;
		
		ContainerAPI.openContainerTile(player, Cast.cast(world.getBlockEntity(pos), TileDarknessGenerator.class));
		return InteractionResult.CONSUME;
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof TileDarknessGenerator tcc)
			tcc.dropContents(pLevel);
		
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPE;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(HORIZONTAL_FACING, ENABLED);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return defaultBlockState().setValue(HORIZONTAL_FACING, pContext.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.DARKNESS_GENERATOR.create(pPos, pState);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.normalizedTicker(pLevel);
	}
}