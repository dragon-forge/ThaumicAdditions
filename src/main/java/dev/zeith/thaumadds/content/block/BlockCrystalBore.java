package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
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

public class BlockCrystalBore
		extends BaseEntityBlock
{
	private static final MapCodec<BlockCrystalBore> CODEC = simpleCodec(BlockCrystalBore::new);

	protected static final VoxelShape SHAPE = Shapes.or(
			box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0),
			box(3.0, 4.0, 3.0, 13.0, 13.0, 13.0)
	);

	public BlockCrystalBore(Properties pProperties)
	{
		super(pProperties.noOcclusion().sound(SoundType.METAL));
	}

	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPE;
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
