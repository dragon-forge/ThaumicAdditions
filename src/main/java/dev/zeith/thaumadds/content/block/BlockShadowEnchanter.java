package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.registry.TTItems;
import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileShadowEnchanter;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.*;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.java.Cast;

public class BlockShadowEnchanter
		extends BaseEntityBlock
{
	private static final VoxelShape SHAPE = box(0, 0, 0, 16, 9.5, 16);
	public static final MapCodec<BlockShadowEnchanter> CODEC = simpleCodec(BlockShadowEnchanter::new);
	
	public BlockShadowEnchanter(Properties props)
	{
		super(props);
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.DIAMOND, this);
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder)
	{
		builder.add(BlockStateProperties.HORIZONTAL_FACING);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
	{
		return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
	{
		return SHAPE;
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState state)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
	{
		var tile = Cast.cast(level.getBlockEntity(pos), TileShadowEnchanter.class);
		if(tile == null) return InteractionResult.PASS;
		ContainerAPI.openContainerTile(player, tile);
		return InteractionResult.SUCCESS;
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		var tile = Cast.cast(level.getBlockEntity(pos), TileShadowEnchanter.class);
		if(tile == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		
		if(stack.is(TTItems.WAND))
		{
			if(!tile.infusing && level instanceof ServerLevel sl)
				tile.startCraft(player);
			return ItemInteractionResult.sidedSuccess(level.isClientSide);
		}
		
		ContainerAPI.openContainerTile(player, tile);
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}
	
	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston)
	{
		if(!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TileShadowEnchanter tile)
		{
			tile.dropContents();
			level.updateNeighbourForOutputSignal(pos, this);
		}
		super.onRemove(state, level, pos, newState, movedByPiston);
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state)
	{
		return TilesTA.SHADOW_ENCHANTER.create(pos, state);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		return BlockAPI.ticker(level);
	}
}