package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.content.tile.TileArcaneSeal;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.*;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.TagAdapter;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

import java.util.List;

public class BlockArcaneSeal
		extends Block
		implements EntityBlock, ICustomBlockItem, IBlockItemRegisterListener
{
	public static final int DEFAULT_DYE_COLOR = 0xFF_FF1E1E;
	
	public static final VoxelShape[] SHAPES = ShapeUtils.createShapesFromUp(box(4.0, 0.0, 4.0, 12.0, 0.5, 12.0));
	
	public BlockArcaneSeal(Properties props)
	{
		super(withOffsetFunction(props.destroyTime(0.1F).dynamicShape().noOcclusion().noCollission()).sound(SoundType.LANTERN));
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
	protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHitResult)
	{
		if(!(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal))
			return InteractionResult.FAIL;
		
		return seal.withRuntime(rt ->
				{
					for(SealEffectInstance<?> fx : rt.instanceList())
					{
						var res = fx.useWithoutItem(pPlayer, pHitResult);
						if(res.consumesAction()) return res;
					}
					return InteractionResult.PASS;
				}, InteractionResult.PASS
		);
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult)
	{
		if(!(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal))
			return ItemInteractionResult.FAIL;
		
		var clientSide = pLevel.isClientSide();
		
		if(pStack.is(ItemsTA.SEAL_SYMBOL))
		{
			AspectInstance aspect = ItemsTA.SEAL_SYMBOL.getAspect(pStack);
			if(aspect == null)
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			
			if(!clientSide)
			{
				for(int i = 0, len = seal.maxSymbols(); i < len; i++)
				{
					var symbol = seal.getSymbol(i);
					if(symbol.isPresent()) continue;
					seal.setSymbol(i, aspect.aspect());
					pLevel.playSound(null, pPos, SoundsTA.RUNE_SET, SoundSource.BLOCKS, 1.0F, 1.0F);
					if(!pPlayer.hasInfiniteMaterials()) pStack.shrink(1);
					break;
				}
			}
			
			return ItemInteractionResult.sidedSuccess(clientSide);
		} else if(pStack.is(TTItems.WAND))
		{
			if(!clientSide)
			{
				for(int i = seal.maxSymbols() - 1; i >= 0; i--)
				{
					var symbol = seal.getSymbol(i);
					if(symbol.isEmpty()) continue;
					seal.setSymbol(i, null);
					pLevel.playSound(null, pPos, TTSounds.ZAP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
					if(!pPlayer.hasInfiniteMaterials()) popResource(pLevel, pPos, ItemsTA.SEAL_SYMBOL.forAspect(symbol.orElseThrow()));
					break;
				}
				
			}
			
			return ItemInteractionResult.sidedSuccess(clientSide);
		}
		
		return seal.withRuntime(rt ->
				{
					for(SealEffectInstance<?> fx : rt.instanceList())
					{
						var res = fx.useItemOn(pStack, pPlayer, pHand, pHitResult);
						if(res.consumesAction()) return res;
					}
					return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
				}, ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
		);
	}
	
	@Override
	public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack)
	{
		super.setPlacedBy(pLevel, pPos, pState, pPlacer, pStack);
	}
	
	@Override
	protected boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos)
	{
		var face = pState.getValue(BlockStateProperties.FACING);
		return canSupportCenter(pLevel, pPos.relative(face.getOpposite()), face);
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
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level pLevel, BlockState pState, BlockEntityType<T> pBlockEntityType)
	{
		return BlockAPI.normalizedTicker(pLevel);
	}
	
	@Override
	public void animateTick(BlockState pState, Level pLevel, BlockPos pPos, RandomSource pRandom)
	{
		if(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal)
		{
			seal.withRuntime(r ->
			{
				if(r.display() != null)
					r.display().animateTick(seal, pRandom);
			});
		}
	}
	
	@Override
	protected void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity)
	{
		if(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal)
			seal.withRuntime(r -> r.entityInside(pEntity));
	}
}