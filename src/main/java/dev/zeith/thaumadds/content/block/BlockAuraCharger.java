package dev.zeith.thaumadds.content.block;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileAuraCharger;
import dev.zeith.thaumadds.init.TilesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;

public class BlockAuraCharger
		extends BaseEntityBlock
{
	private static final MapCodec<BlockAuraCharger> CODEC = simpleCodec(BlockAuraCharger::new);
	
	protected static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 9.0, 14.0);
	
	public BlockAuraCharger(Properties pProperties)
	{
		super(pProperties.noOcclusion().sound(SoundType.STONE));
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
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.AURA_CHARGER.create(pPos, pState);
	}
	
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.ticker(pLevel);
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pMovedByPiston)
	{
		if(pState.hasBlockEntity() && !pState.is(pNewState.getBlock()) && pLevel.getBlockEntity(pPos) instanceof TileAuraCharger tac)
			tac.dropContents(pLevel);
		super.onRemove(pState, pLevel, pPos, pNewState, pMovedByPiston);
	}
}