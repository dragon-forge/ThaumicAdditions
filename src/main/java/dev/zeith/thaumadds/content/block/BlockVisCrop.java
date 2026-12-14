package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.tile.TileVisHolder;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.*;
import org.zeith.hammerlib.api.blocks.INoItemBlock;

import java.util.List;

public class BlockVisCrop
		extends CropBlock
		implements INoItemBlock, EntityBlock
{
	public static final IntegerProperty AGE = BlockStateProperties.AGE_4;
	
	public BlockVisCrop(Properties props)
	{
		super(props);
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
		return 4;
	}
	
	@Override
	protected int getBonemealAgeIncrease(Level level)
	{
		return Mth.nextInt(level.random, 0, 1);
	}
	
	@Override
	protected @NotNull ItemLike getBaseSeedId()
	{
		return ItemsTA.VOID_SEED;
	}
	
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
	{
		if(level.getBlockEntity(pos) instanceof TileVisHolder holder)
			return holder.itemOf(ItemsTA.VIS_SEEDS);
		return ItemStack.EMPTY;
	}
	
	@Override
	protected List<ItemStack> getDrops(BlockState pState, LootParams.Builder pParams)
	{
		LootParams pars = pParams.withParameter(LootContextParams.BLOCK_STATE, pState).create(LootContextParamSets.BLOCK);
		if(!(pars.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof TileVisHolder holder)) return List.of();
		ServerLevel level = pars.getLevel();
		var tool = pars.getParameter(LootContextParams.TOOL);
		
		var a = holder.aspect;
		if(a == null || a.aspect() == null || !a.aspect().isBound()) return List.of();
		var aspectHolder = a.aspect();
		var key = aspectHolder.getKey().location();
		
		var rand = level.getRandomSequence(InfoTA.id("vis_crops/" + key.getNamespace() + "/" + key.getPath()));
		
		NonNullList<ItemStack> drops = NonNullList.create();
		drops.add(holder.itemOf(ItemsTA.VIS_SEEDS));
		
		if(!isMaxAge(pState)) return drops;
		
		int fortune = tool.getEnchantmentLevel(level.registryAccess().holderOrThrow(Enchantments.FORTUNE));
		int count = 1 + rand.nextInt(2);
		for(int i = 0; i < count; i++)
			drops.add(holder.itemOf(ItemsTA.VIS_POD));
		for(int i = 0; i < Math.min(4, 1 + fortune); ++i)
			if(rand.nextInt(20) == 0)
				drops.add(holder.itemOf(ItemsTA.VIS_SEEDS));
		
		return drops;
	}
	
	@Override
	public @Nullable BlockEntity newBlockEntity(BlockPos pPos, BlockState pState)
	{
		return TilesTA.VIS_HOLDER.create(pPos, pState);
	}
}