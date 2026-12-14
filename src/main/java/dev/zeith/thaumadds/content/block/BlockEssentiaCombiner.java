package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileEssentiaCombiner;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

public class BlockEssentiaCombiner
		extends BaseEntityBlock
{
	private static final MapCodec<BlockEssentiaCombiner> CODEC = simpleCodec(BlockEssentiaCombiner::new);
	
	protected static final VoxelShape[] SHAPES = ShapeUtils.createHorizontalShapes(
			Shapes.or(
					box(5, 5, 5, 11, 11, 11),
					box(6, 11, 6, 10, 14, 10),
					box(5, 14, 5, 11, 16, 11),
					// Side tubes:
					box(0, 6, 6, 5, 10, 10),
					box(11, 6, 6, 16, 10, 10),
					// Side connectors:
					box(14, 5, 5, 16, 11, 11),
					box(0, 5, 5, 2, 11, 11)
			)
	);
	
	public BlockEssentiaCombiner(Properties pProperties)
	{
		super(pProperties.noOcclusion().sound(SoundType.WOOD));
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPES[pState.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue()];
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
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, pContext.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.HORIZONTAL_FACING);
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.ESSENTIA_COMBINER.create(pPos, pState);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.ticker(pLevel);
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(pState.hasBlockEntity() && !pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof TileEssentiaCombiner tec)
			tec.dropContents(pLevel);
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
}
