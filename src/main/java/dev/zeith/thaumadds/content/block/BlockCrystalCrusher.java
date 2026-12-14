package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileCrystalCrusher;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.*;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.java.Cast;

public class BlockCrystalCrusher
		extends BaseEntityBlock
{
	private static final MapCodec<BlockCrystalCrusher> CODEC = simpleCodec(BlockCrystalCrusher::new);
	
	protected static final VoxelShape SHAPE = Shapes.or(
			box(1.0, 0.0, 1.0, 15.0, 3.0, 15.0),
			box(7.0, 3.0, 7.0, 9.0, 5.0, 9.0),
			box(1.0, 5.0, 1.0, 15.0, 8.0, 15.0)
	);
	
	public BlockCrystalCrusher(Properties pProperties)
	{
		super(pProperties.noOcclusion().sound(SoundType.METAL));
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.STONE, this);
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
	public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult ray)
	{
		if(world.isClientSide()) return InteractionResult.SUCCESS;
		
		ContainerAPI.openContainerTile(player, Cast.cast(world.getBlockEntity(pos), TileCrystalCrusher.class));
		return InteractionResult.CONSUME;
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(!pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof TileCrystalCrusher tcc)
			tcc.dropContents(pLevel);
		
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.CRYSTAL_CRUSHER.create(pPos, pState);
	}
	
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.ticker(pLevel);
	}
}