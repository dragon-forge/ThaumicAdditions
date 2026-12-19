package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.content.block.base.WaterloggableBlock;
import dev.zeith.thaumadds.content.tile.TileArcaneSeal;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.net.S2CUpdateSealGlobe;
import net.minecraft.core.*;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.zeith.hammerlib.api.blocks.*;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.TagAdapter;
import org.zeith.hammerlib.net.Network;
import org.zeith.hammerlib.util.AABBUtils;
import org.zeith.hammerlib.util.colors.ColorHelper;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

import java.util.List;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

public class BlockArcaneSeal
		extends WaterloggableBlock
		implements EntityBlock, ICustomBlockItem, IBlockItemRegisterListener, SimpleWaterloggedBlock
{
	public static final int DEFAULT_DYE_COLOR = 0xFF_FF1E1E;
	
	public static final VoxelShape[] SHAPES = ShapeUtils.createShapesFromUp(box(4.0, 0.0, 4.0, 12.0, 0.5, 12.0));
	
	public BlockArcaneSeal(Properties props)
	{
		super(withOffsetFunction(props.destroyTime(0.5F).dynamicShape().noOcclusion().noCollission()).sound(SoundType.LANTERN));
		registerDefaultState(defaultBlockState()
				.setValue(POWER, 0)
				.setValue(FACING, Direction.UP)
		);
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		super.createBlockStateDefinition(pBuilder);
		pBuilder.add(FACING);
		pBuilder.add(POWER);
	}
	
	public static Properties withOffsetFunction(Properties props)
	{
		props.offsetFunction = BlockArcaneSeal::evalOffset;
		return props;
	}
	
	public static Vec3 evalOffset(BlockState pState, BlockGetter pLevel, BlockPos pPos)
	{
		Direction facing = pState.getValue(FACING).getOpposite();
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
					pStack.consume(1, pPlayer);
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
		} else if(pStack.is(ItemsTA.SEAL_GLOBE))
		{
			if(!clientSide)
				Network.sendTo(pPlayer, new S2CUpdateSealGlobe(seal.getSymbols(), seal.maxSymbols(), seal.getDescription()));
			else
			{
				ThaumicAdditions.PROXY.openSealGlobe(seal);
				pLevel.playSound(pPlayer, pPos, SoundsTA.RUNE_SET, SoundSource.PLAYERS, 0.5F, 1.0F);
			}
			
			return ItemInteractionResult.sidedSuccess(clientSide);
		} else if(pStack.is(ItemsTA.SEAL_TOME))
		{
			var i = seal.withRuntime(rt ->
					{
						ThaumicAdditions.PROXY.openSealTome(pLevel, rt.combination());
						pLevel.playSound(pPlayer, pPlayer.blockPosition(), TTSounds.PAGETURN.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
						return ItemInteractionResult.sidedSuccess(clientSide);
					}, ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
			);
			if(i.consumesAction())
				return i;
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
		if(pPlacer != null && pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal)
			seal.owner.set(pPlacer.getUUID());
	}
	
	@Override
	protected boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos)
	{
		return !pLevel.isEmptyBlock(pPos.relative(pState.getValue(FACING).getOpposite()));
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPES[pState.getValue(FACING).ordinal()];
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
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return super.getStateForPlacement(pContext).setValue(FACING, pContext.getClickedFace());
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
		if(pState.getValue(POWER) > 0 && pRandom.nextFloat() < 0.25F)
			makeParticle(pState, pLevel, pPos, pState.getValue(POWER), pRandom);
		
		if(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal)
		{
			seal.withRuntime(r ->
			{
				for(SealEffectInstance<?> f : r)
					f.animateTick(pLevel, pPos, pRandom);
			});
		}
	}
	
	@Override
	protected void entityInside(BlockState pState, Level pLevel, BlockPos pPos, Entity pEntity)
	{
		if(pLevel.getBlockEntity(pPos) instanceof TileArcaneSeal seal)
			seal.withRuntime(r -> r.entityInside(pEntity));
	}
	
	@Override
	protected int getSignal(BlockState pBlockState, BlockGetter pBlockAccess, BlockPos pPos, Direction pSide)
	{
		return pBlockState.getValue(POWER);
	}
	
	@Override
	protected int getDirectSignal(BlockState pBlockState, BlockGetter pBlockAccess, BlockPos pPos, Direction pSide)
	{
		return pBlockState.getValue(FACING) == pSide ? pBlockState.getValue(POWER) : 0;
	}
	
	@Override
	protected void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving)
	{
		if(!pIsMoving && !pState.is(pNewState.getBlock()))
		{
			super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
			this.updateNeighbours(pState, pLevel, pPos);
		}
	}
	
	private void updateNeighbours(BlockState pState, Level pLevel, BlockPos pPos)
	{
		pLevel.updateNeighborsAt(pPos, this);
		pLevel.updateNeighborsAt(pPos.relative(pState.getValue(FACING).getOpposite()), this);
	}
	
	private static void makeParticle(BlockState pState, LevelAccessor pLevel, BlockPos pPos, int power, RandomSource rng)
	{
		var shape = pState.getShape(pLevel, pPos).bounds();
		var point = AABBUtils.randomPosWithin(shape, rng);
		double x = pPos.getX() + point.x;
		double y = pPos.getY() + point.y;
		double z = pPos.getZ() + point.z;
		int colorForPower = RedStoneWireBlock.getColorForPower(power);
		pLevel.addParticle(new DustParticleOptions(new Vector3f(
						ColorHelper.getRed(colorForPower),
						ColorHelper.getGreen(colorForPower),
						ColorHelper.getBlue(colorForPower)
				), 0.5F
				), x, y, z, 0.0, 0.0, 0.0
		);
	}
	
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
	{
		var stack = super.getCloneItemStack(state, target, level, pos, player);
		if(level.getBlockEntity(pos) instanceof TileArcaneSeal seal)
			stack.applyComponents(seal.collectComponents());
		return stack;
	}
}