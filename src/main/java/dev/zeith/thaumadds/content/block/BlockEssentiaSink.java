package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileEssentiaSink;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.Util;
import net.minecraft.core.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.IHitsDifferentTargetBlock;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

import static dev.zeith.thaumadds.content.block.BlockCrystalLamp.ALT;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public class BlockEssentiaSink
		extends BaseEntityBlock
		implements IHitsDifferentTargetBlock
{
	private static final MapCodec<BlockEssentiaSink> CODEC = simpleCodec(BlockEssentiaSink::new);
	
	private static final VoxelShape[] SHAPES = ShapeUtils.createHorizontalShapes(Shapes.or(
			box(1, 0, 1, 3, 14, 3),
			box(13, 0, 1, 15, 14, 3),
			box(1, 0, 13, 3, 14, 15),
			box(13, 0, 13, 15, 14, 15),
			
			box(1, 10.75, 1, 15, 14, 15),
			box(0, 14, 0, 16, 16, 16),
			
			box(7, 9.5, 13.5, 9, 26.0, 15.5),
			box(7, 24, 7, 9, 26, 13.5),
			box(6, 22.5, 6, 10, 28, 10)
	));
	private static final VoxelShape[] SHAPES_ALT = Util.make(SHAPES.clone(), s ->
			{
				for(int i = 0; i < s.length; i++)
					s[i] = s[i].move(0, -1, 0);
			}
	);
	
	public BlockEssentiaSink(Properties properties)
	{
		super(properties.noOcclusion().sound(SoundType.WOOD));
		registerDefaultState(defaultBlockState()
				.setValue(HORIZONTAL_FACING, Direction.NORTH)
				.setValue(ALT, false)
		);
		BlockHarvestAdapter.bindToolType(BlockHarvestAdapter.MineableType.AXE, this);
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
	{
		VoxelShape[] shapes = state.getValue(ALT) ? SHAPES_ALT : SHAPES;
		return shapes[state.getValue(HORIZONTAL_FACING).get2DDataValue()];
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState state)
	{
		return state.getValue(ALT) ? RenderShape.INVISIBLE : RenderShape.MODEL;
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
	{
		BlockPos pos = context.getClickedPos();
		if(context.getLevel().getBlockState(pos.above()).canBeReplaced())
			return defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
		return null;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(HORIZONTAL_FACING, ALT);
	}
	
	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
	{
		return state.getValue(ALT) ? null : TilesTA.ESSENTIA_SINK.create(pos, state);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		return state.getValue(ALT) ? null : BlockAPI.ticker(level);
	}
	
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
	{
		if(level.isClientSide()) return InteractionResult.SUCCESS;
		if(state.getValue(ALT))
		{
			pos = pos.below();
			state = level.getBlockState(pos);
			if(!state.is(this) || state.getValue(ALT)) return InteractionResult.PASS;
		}
		if(!(level.getBlockEntity(pos) instanceof TileEssentiaSink sink)) return InteractionResult.PASS;
		
		ItemStack held = player.getMainHandItem();
		if(sink.getItem().isEmpty() && !held.isEmpty() && sink.setItem(held))
		{
			if(!player.getAbilities().instabuild)
				held.shrink(1);
		} else if(!sink.getItem().isEmpty())
		{
			ItemStack extracted = sink.removeItem();
			if(!player.getInventory().add(extracted))
				player.drop(extracted, false);
		}
		
		return InteractionResult.CONSUME;
	}
	
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved)
	{
		if(!state.is(newState.getBlock()))
		{
			if(!level.isClientSide)
			{
				BlockPos pairedPos = state.getValue(ALT) ? pos.below() : pos.above();
				BlockState pairedState = level.getBlockState(pairedPos);
				if(pairedState.is(this)
						&& pairedState.getValue(ALT) != state.getValue(ALT)
						&& pairedState.getValue(HORIZONTAL_FACING) == state.getValue(HORIZONTAL_FACING))
				{
					if(state.getValue(ALT))
						Block.dropResources(pairedState, level, pairedPos, level.getBlockEntity(pairedPos));
					level.removeBlock(pairedPos, false);
				}
			}
			if(level.getBlockEntity(pos) instanceof TileEssentiaSink sink)
				sink.dropContents(level);
		}
		super.onRemove(state, level, pos, newState, moved);
	}
	
	@Override
	public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack)
	{
		super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
		if(!pLevel.isClientSide)
		{
			BlockPos blockpos = pPos.above();
			if(pLevel.getBlockState(blockpos).canBeReplaced())
				pLevel.setBlock(blockpos, pState.setValue(ALT, true), 3);
			else
				pLevel.removeBlock(pPos, false);
			pLevel.blockUpdated(pPos, Blocks.AIR);
			pState.updateNeighbourShapes(pLevel, pPos, 3);
		}
	}
	
	@Override
	public BlockPos alterHitPosition(Level level, BlockPos pos, BlockState state)
	{
		return state.getValue(ALT) ? pos.below() : pos;
	}
}