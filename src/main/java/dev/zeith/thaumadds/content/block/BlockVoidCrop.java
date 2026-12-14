package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.init.ItemsTA;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.blocks.INoItemBlock;

public class BlockVoidCrop
		extends CropBlock
		implements INoItemBlock
{
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	
	public BlockVoidCrop(Properties properties)
	{
		super(properties);
	}
	
	@Override
	protected void randomTick(BlockState pState, ServerLevel pLevel, BlockPos pPos, RandomSource pRandom)
	{
		if(!pLevel.isAreaLoaded(pPos, 1)) return;
		if(pLevel.getRawBrightness(pPos, 0) < 9)
		{
			int age = this.getAge(pState);
			if(age < this.getMaxAge())
			{
				float f = getGrowthSpeed(pState, pLevel, pPos) * 0.25F;
				if(CommonHooks.canCropGrow(pLevel, pPos, pState, pRandom.nextInt((int) (25.0F / f) + 1) == 0))
				{
					pLevel.setBlock(pPos, this.getStateForAge(age + 1), 2);
					CommonHooks.fireCropGrowPost(pLevel, pPos, pState);
				}
			}
		}
	}
	
	@Override
	protected boolean canSurvive(BlockState pState, LevelReader pLevel, BlockPos pPos)
	{
		var soilDecision = pLevel.getBlockState(pPos.below()).canSustainPlant(pLevel, pPos.below(), Direction.UP, pState);
		if(!soilDecision.isDefault()) return soilDecision.isTrue();
		if(!hasSufficientDark(pLevel, pPos)) return false;
		BlockPos blockpos = pPos.below();
		BlockState belowBlockState = pLevel.getBlockState(blockpos);
		return this.mayPlaceOn(belowBlockState, pLevel, blockpos);
	}
	
	public static boolean hasSufficientDark(LevelReader pLevel, BlockPos pPos)
	{
		return pLevel.getRawBrightness(pPos, 0) < 8;
	}
	
	@Override
	protected IntegerProperty getAgeProperty()
	{
		return AGE;
	}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
	{
		builder.add(AGE);
	}
	
	@Override
	public int getMaxAge()
	{
		return 3;
	}
	
	@Override
	protected int getBonemealAgeIncrease(Level level)
	{
		return Mth.nextInt(level.random, 0, 1) * Mth.nextInt(level.random, 0, 1);
	}
	
	@Override
	protected @NotNull ItemLike getBaseSeedId()
	{
		return ItemsTA.VOID_SEED;
	}
}