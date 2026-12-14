package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.taint.item.*;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.content.tile.TileVisHolder;
import dev.zeith.thaumadds.init.TilesTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.lighting.ColoredLight;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;
import org.zeith.hammerlib.util.colors.ColorHelper;

import java.util.List;

public class BlockCrystalLamp
		extends Block
		implements EntityBlock, IGlowingBlock
{
	public static final BooleanProperty ALT = BooleanProperty.create("alt");
	
	public BlockCrystalLamp(Properties props)
	{
		super(props.lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 13 : 0));
		registerDefaultState(this.stateDefinition.any().setValue(BlockStateProperties.LIT, false));
		BlockHarvestAdapter.bindToolType(BlockHarvestAdapter.MineableType.AXE, this);
	}
	
	@Override
	protected List<ItemStack> getDrops(BlockState pState, LootParams.Builder pParams)
	{
		List<ItemStack> lst = NonNullList.create();
		LootParams params = pParams.withParameter(LootContextParams.BLOCK_STATE, pState).create(LootContextParamSets.BLOCK);
		if(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileVisHolder t)
		{
			var ec = t.essentiaCrystal();
			if(!ec.isEmpty()) lst.add(ec);
		}
		lst.addAll(super.getDrops(pState, pParams));
		return lst;
	}
	
	@Override
	protected ItemInteractionResult useItemOn(ItemStack pStack, BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult)
	{
		ItemStack held = pPlayer.getItemInHand(pHand);
		if(held.is(TTItems.ESSENTIA_CRYSTAL))
		{
			boolean[] hasInserted = {false};
			var prev = activate(pLevel, pPos, ItemEssentiaCrystal.aspectOf(held), hasInserted);
			
			if(hasInserted[0])
			{
				if(!pPlayer.hasInfiniteMaterials())
				{
					pStack.shrink(1);
					if(prev != null)
						popResource(pLevel, pPos, EssentiaCrystalFactory.of(prev));
				}
				
				crystalSound(pLevel, pPos);
			}
			
			return ItemInteractionResult.sidedSuccess(pLevel.isClientSide());
		}
		
		return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	
	@Override
	protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHitResult)
	{
		if(pPlayer.isShiftKeyDown() && pState.getValue(BlockStateProperties.LIT))
		{
			var prev = deactivate(pLevel, pPos);
			if(prev != null) crystalSound(pLevel, pPos);
			if(prev != null && !pPlayer.hasInfiniteMaterials())
				popResource(pLevel, pPos, EssentiaCrystalFactory.of(prev));
			return InteractionResult.sidedSuccess(pLevel.isClientSide());
		}
		return InteractionResult.PASS;
	}
	
	public Holder<IAspect> activate(Level world, BlockPos pos, Holder<IAspect> aspect, boolean[] hasInserted)
	{
		var state = world.getBlockState(pos);
		if(world.getBlockEntity(pos) instanceof TileVisHolder tvh && state.is(this))
		{
			var prev = tvh.aspect != null ? tvh.aspect.aspect() : null;
			if(AspectUtil.same(prev, aspect)) return null; // Nothing changed.
			
			tvh.setAspect(aspect);
			world.setBlockAndUpdate(pos, state
					.setValue(BlockStateProperties.LIT, tvh.aspect != null)
					.setValue(ALT, !state.getValue(ALT))
			);
			hasInserted[0] = true;
			
			return prev;
		}
		return null;
	}
	
	public Holder<IAspect> deactivate(Level world, BlockPos pos)
	{
		var state = world.getBlockState(pos);
		if(world.getBlockEntity(pos) instanceof TileVisHolder tvh && state.is(this))
		{
			var prev = tvh.aspect != null ? tvh.aspect.aspect() : null;
			tvh.setAspect(null);
			world.setBlockAndUpdate(pos, state
					.setValue(BlockStateProperties.LIT, tvh.aspect != null)
					.setValue(ALT, !state.getValue(ALT))
			);
			return prev;
		}
		return null;
	}
	
	public void crystalSound(Level world, BlockPos pos)
	{
		world.playSound(null, pos, TTSounds.CRYSTAL.get(), SoundSource.BLOCKS, 0.5F, 0.4F / (world.random.nextFloat() * 0.4F + 0.8F));
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder)
	{
		pBuilder.add(BlockStateProperties.LIT, ALT);
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.VIS_HOLDER.create(pPos, pState);
	}
	
	@Override
	public @Nullable ColoredLight produceColoredLight(Level level, BlockPos pos, BlockState state, float partialTicks)
	{
		if(level.getBlockEntity(pos) instanceof TileVisHolder tvh && tvh.aspect != null)
		{
			int color = tvh.aspect.color();
			return new ColoredLight(pos, ColorHelper.getRed(color), ColorHelper.getGreen(color), ColorHelper.getBlue(color), 14);
		}
		return null;
	}
}