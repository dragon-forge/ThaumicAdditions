package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.*;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

public class BlockCrystalBore
		extends BaseEntityBlock
{
	private static final MapCodec<BlockCrystalBore> CODEC = simpleCodec(BlockCrystalBore::new);
	
	protected static final VoxelShape[] HORIZONTAL_SHAPES = ShapeUtils.createHorizontalShapes(Shapes.or(
			// Stone Base
			box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0),
			box(2.0, 2.0, 9.0, 14.0, 14.0, 13.0),
			
			// Drill
			box(4.0, 4.0, 6.0, 12.0, 12.0, 9.0),
			box(5.5, 5.5, 1.0, 10.5, 10.5, 6.0),
			box(6.5, 6.5, -1.0, 9.5, 9.5, 1.0),
			box(7.5, 7.5, -4.0, 8.5, 8.5, -1.0)
	));
	
	protected static final VoxelShape SHAPE_DOWN = Shapes.or(
			// Stone Base
			box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0),
			box(2.0, 9.0, 2.0, 14.0, 13.0, 14.0),
			
			// Drill
			box(4.0, 6.0, 4.0, 12.0, 9.0, 12.0),
			box(5.5, 1.0, 5.5, 10.5, 6.0, 10.5),
			box(6.5, -1.0, 6.5, 9.5, 1.0, 9.5),
			box(7.5, -4.0, 7.5, 8.5, -1.0, 8.5)
	);
	
	protected static final VoxelShape SHAPE_UP = Shapes.or(
			// Stone Base
			box(0.0, 0.0, 0.0, 16.0, 3.0, 16.0),
			box(2.0, 3.0, 2.0, 14.0, 7.0, 14.0),
			
			// Drill
			box(4.0, 7.0, 4.0, 12.0, 10.0, 12.0),
			box(5.5, 10.0, 5.5, 10.5, 15.0, 10.5),
			box(6.5, 15.0, 6.5, 9.5, 17.0, 9.5),
			box(7.5, 17.0, 7.5, 8.5, 20.0, 8.5)
	);
	
	public BlockCrystalBore(Properties pProperties)
	{
		super(pProperties.noOcclusion().sound(SoundType.METAL));
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON, this);
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		var dir = pState.getValue(BlockStateProperties.FACING);
		if(dir.getAxis().isHorizontal())
			return HORIZONTAL_SHAPES[dir.get2DDataValue()];
		return dir == Direction.DOWN ? SHAPE_DOWN : SHAPE_UP;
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
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return defaultBlockState().setValue(BlockStateProperties.FACING, pContext.getNearestLookingDirection().getOpposite());
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.FACING);
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.CRYSTAL_BORE.create(pPos, pState);
	}
	
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.ticker(pLevel);
	}
}