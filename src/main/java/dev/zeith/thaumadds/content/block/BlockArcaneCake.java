package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.tile.TileArcaneCake;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.IItemPropertySupplier;
import org.zeith.hammerlib.util.java.Cast;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

public class BlockArcaneCake
		extends CakeBlock
		implements EntityBlock, IItemPropertySupplier
{
	public static final MapCodec<BlockArcaneCake> CODEC = simpleCodec(BlockArcaneCake::new);
	
	protected static final VoxelShape[][] SHAPE_BY_BITE_ROTATED = ShapeUtils.createHorizontalShapes(SHAPE_BY_BITE);
	
	public BlockArcaneCake(Properties pProperties)
	{
		super(pProperties.randomTicks());
		registerDefaultState(defaultBlockState()
				.setValue(BITES, 0)
				.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)
		);
	}
	
	public static int getCakeColor(ItemStack stack, int layer)
	{
		if(layer == 1)
		{
			var ec = stack.get(DataComponentsTA.VIS_SALT);
			if(ec != null && !ec.isEmpty()) return AspectUtil.getColor(ec.contents());
			return 0xFFFF5555;
		}
		
		return 0xFFFFFFFF;
	}
	
	@Override
	protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext)
	{
		return SHAPE_BY_BITE_ROTATED[pState.getValue(BlockStateProperties.HORIZONTAL_FACING).get2DDataValue()][pState.getValue(BITES)];
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult)
	{
		// Don't turn into candle cake.
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	
	@Override
	protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHitResult)
	{
		if(pLevel.isClientSide)
		{
			if(eat(pLevel, pPos, pState, pPlayer).consumesAction())
			{
				return InteractionResult.SUCCESS;
			}
			
			if(pPlayer.getItemInHand(InteractionHand.MAIN_HAND).isEmpty())
			{
				return InteractionResult.CONSUME;
			}
		}
		
		return eat(pLevel, pPos, pState, pPlayer);
	}
	
	protected InteractionResult eat(Level pLevel, BlockPos pPos, BlockState pState, Player pPlayer)
	{
		if(pPlayer instanceof FakePlayer)
			return InteractionResult.PASS;
		
		TileArcaneCake cake = Cast.cast(pLevel.getBlockEntity(pPos), TileArcaneCake.class);
		
		if(!pPlayer.canEat(false) && !pPlayer.isCreative() && (cake == null || cake.getSalt().isEmpty()))
		{
			return InteractionResult.PASS;
		} else
		{
			int i = pState.getValue(BITES);
			
			boolean consumeCake = false;
			
			// If player is not sneaking, don't let them gobble up the last bite.
			if(i < 6 || pPlayer.isShiftKeyDown())
			{
				consumeCake = true;
				
				pPlayer.awardStat(Stats.EAT_CAKE_SLICE);
				pPlayer.getFoodData().eat(4, 1.0F);
				pLevel.gameEvent(pPlayer, GameEvent.EAT, pPos);
				if(cake != null)
					AspectUtil.applyAspectEffects(pPlayer, asItem().getDefaultInstance(), cake.getSalt());
			}
			
			if(consumeCake)
			{
				if(i < 6)
				{
					pLevel.setBlock(pPos, pState.setValue(BITES, i + 1), 3);
				} else
				{
					pLevel.removeBlock(pPos, false);
					pLevel.gameEvent(pPlayer, GameEvent.BLOCK_DESTROY, pPos);
				}
			}
			
			return InteractionResult.SUCCESS;
		}
	}
	
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext pContext)
	{
		return defaultBlockState()
				.setValue(BITES, 0)
				.setValue(BlockStateProperties.HORIZONTAL_FACING, pContext.getHorizontalDirection().getOpposite());
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		super.createBlockStateDefinition(pBuilder);
		pBuilder.add(BlockStateProperties.HORIZONTAL_FACING);
	}
	
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand)
	{
		if(rand.nextInt(3) == 0)
		{
			int bites = state.getValue(BITES);
			if(bites > 0)
				level.setBlockAndUpdate(pos, state.setValue(BITES, bites - 1));
		}
	}
	
	@Override
	public MapCodec<CakeBlock> codec()
	{
		return Cast.cast(CODEC);
	}
	
	@Override
	protected RenderShape getRenderShape(BlockState pState)
	{
		return RenderShape.MODEL;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.ARCANE_CAKE.create(pPos, pState);
	}
	
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
	{
		if(level.getBlockEntity(pos) instanceof TileArcaneCake arc)
		{
			var it = new ItemStack(this);
			it.set(DataComponentsTA.VIS_SALT, new EssentiaList(arc.getSalt()));
			return it;
		}
		return super.getCloneItemStack(state, target, level, pos, player);
	}
	
	@Override
	public Item.Properties createItemProperties(Item.Properties props)
	{
		return props.stacksTo(1);
	}
}