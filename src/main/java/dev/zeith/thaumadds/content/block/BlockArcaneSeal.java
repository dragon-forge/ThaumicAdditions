package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.content.tile.TileArcaneSeal;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.VoxelShapeUtils;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.*;
import org.zeith.hammerlib.core.adapter.TagAdapter;

import java.util.List;

public class BlockArcaneSeal
		extends Block
		implements EntityBlock, ICustomBlockItem, IBlockItemRegisterListener
{
	public static final int DEFAULT_DYE_COLOR = 0xFF_E8756F;
	
	public static final VoxelShape[] SHAPES = VoxelShapeUtils.createShapesFromUp(box(4.0, 0.0, 4.0, 12.0, 0.5, 12.0));
	
	public BlockArcaneSeal(Properties props)
	{
		super(withOffsetFunction(props.destroyTime(0.1F).dynamicShape().noOcclusion().noCollission()));
	}
	
	public static Properties withOffsetFunction(Properties props)
	{
		props.offsetFunction = BlockArcaneSeal::evalOffset;
		return props;
	}
	
	public static Vec3 evalOffset(BlockState pState, BlockGetter pLevel, BlockPos pPos)
	{
		Direction facing = pState.getValue(BlockStateProperties.FACING).getOpposite();
		return Vec3.atLowerCornerOf(facing.getNormal()).scale(0.5 - (0.5 / 16.0) * 0.5);
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPES[pState.getValue(BlockStateProperties.FACING).ordinal()];
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	protected List<ItemStack> getDrops(BlockState pState, LootParams.Builder pParams)
	{
		List<ItemStack> lst = NonNullList.create();
		LootParams params = pParams.withParameter(LootContextParams.BLOCK_STATE, pState).create(LootContextParamSets.BLOCK);
		if(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileArcaneSeal t)
		{
			for(int i = 0, len = t.maxSymbols(); i < len; i++)
			{
				var asp = t.getSymbol(i).orElse(null);
				if(asp == null) continue;
				lst.add(ItemsTA.SEAL_SYMBOL.forAspect(asp));
			}
		}
		lst.addAll(super.getDrops(pState, pParams));
		return lst;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		super.createBlockStateDefinition(pBuilder);
		pBuilder.add(BlockStateProperties.FACING);
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return defaultBlockState().setValue(BlockStateProperties.FACING, pContext.getClickedFace());
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.ARCANE_SEAL.create(pPos, pState);
	}
	
	@Override
	public void onItemPostRegistered(Item item, ResourceLocation id)
	{
		TagAdapter.bind(ItemTags.DYEABLE, item);
	}
}