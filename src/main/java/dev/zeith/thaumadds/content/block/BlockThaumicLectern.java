package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.content.research.book.ThaumonomiconClientOpener;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

public class BlockThaumicLectern
		extends Block
{
	public static final VoxelShape[] SHAPES = ShapeUtils.createHorizontalShapes(Shapes.or(
			box(1, 0, 2, 15, 2, 14),
			box(3, 2, 5, 13, 13, 12),
			box(2, 10, 2, 14, 16, 14)
	));
	
	public BlockThaumicLectern(Properties props)
	{
		super(props.dynamicShape().noOcclusion());
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPES[pState.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue()];
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.HORIZONTAL_FACING);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return super.getStateForPlacement(pContext).setValue(BlockStateProperties.HORIZONTAL_FACING, pContext.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
	{
		if(player instanceof ServerPlayer p && !(player instanceof FakePlayer))
			ResearchManager.complete(p, TTIds.rl("gotthaumonomicon"));
		if(level.isClientSide())
		{
			ThaumonomiconClientOpener.open();
			level.playSound(player, pos, TTSounds.PAGETURN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
		}
		return ItemInteractionResult.sidedSuccess(level.isClientSide);
	}
}