package dev.zeith.thaumadds.api.seal.effect;

import dev.zeith.lzvm.jvm.*;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.utils.ForwardingQuery;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.util.molang.MoExpression;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.api.io.IAutoNBTSerializable;

import java.util.*;

public abstract class SealEffectInstance<EFFECT>
		implements IAutoNBTSerializable, ISealEffectInstanceBase
{
	protected final ISealEntity seal;
	protected final EFFECT config;
	protected final Query query;
	protected int lastWorkingTick = -1000;
	protected int workTimeout = 20;
	
	protected final LzExpression condition;
	protected final LzExpression onWork;
	
	public SealEffectInstance(ISealEntity seal, EFFECT config)
	{
		this.seal = seal;
		this.config = config;
		
		var globalQuery = seal.getSealQuery();
		var scoped = new ForwardingQuery(globalQuery);
		registerScoped(scoped, scoped.registerAllFunctions());
		if(scoped.hasOwnFunctions()) this.query = scoped;
		else this.query = globalQuery;
		
		if(config instanceof ISealEffectInterval iv)
			workTimeout = iv.interval();
		
		if(config instanceof ISealEffectCondition fx)
			this.condition = createExpression(fx.condition());
		else
			this.condition = new ConstantExpression(1);
		
		if(config instanceof ISealEffect fx)
			this.onWork = createExpression(fx.onWork());
		else
			this.onWork = new ConstantExpression(1);
	}
	
	public boolean checkCondition()
	{
		return LzMath.isNotZero(condition.get());
	}
	
	protected void stayWorking()
	{
		this.lastWorkingTick = seal.tickCount();
	}
	
	public void registerGlobalFunctions(IFunctionRegistry registry)
	{
	}
	
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		registry.register("seal.work", ticks ->
				{
					stayWorking();
					workTimeout = (int) ticks;
					return LzMath.coerce(ticks > 0);
				}
		);
		registry.register("seal.work", () ->
				{
					stayWorking();
					return 1;
				}
		);
	}
	
	public void populateDescription(SealRuntime runtime, SealDescriptionBuilder builder)
	{
	}
	
	protected final @NotNull LzExpression createExpression(@Nullable MoExpression expression)
	{
		return createExpression(expression, 0.0, query);
	}
	
	protected final @NotNull LzExpression createExpression(@Nullable MoExpression expression, double fallback)
	{
		return createExpression(expression, fallback, query);
	}
	
	protected final @NotNull LzExpression createExpression(@Nullable MoExpression expression, Query customQuery)
	{
		return createExpression(expression, 0.0, customQuery);
	}
	
	protected final @NotNull LzExpression createExpression(@Nullable MoExpression expression, double fallback, Query customQuery)
	{
		if(expression == null)
			return new ConstantExpression(fallback);
		try
		{
			return expression.instantiate(customQuery);
		} catch(Exception e)
		{
			ThaumicAdditions.log.error("Failed to evaluate seal expression: {}", expression.expression(), e);
			return new ConstantExpression(fallback);
		}
	}
	
	public final ISealEntity getSeal()
	{
		return this.seal;
	}
	
	public void animateTick(Level level, BlockPos pos, RandomSource random) {}
	
	public void dispose() {}
	
	public ItemInteractionResult useItemOn(ItemStack pStack, Player pPlayer, InteractionHand pHand, BlockHitResult pHitResult)
	{
		return onSealActivated(pPlayer, pHitResult, pHand, pStack) ? ItemInteractionResult.sidedSuccess(pPlayer.level().isClientSide()) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
	}
	
	public InteractionResult useWithoutItem(Player pPlayer, BlockHitResult pHitResult)
	{
		return onSealActivated(pPlayer, pHitResult, InteractionHand.MAIN_HAND, ItemStack.EMPTY) ? InteractionResult.sidedSuccess(pPlayer.level().isClientSide()) : InteractionResult.PASS;
	}
	
	protected boolean onSealActivated(Player pPlayer, BlockHitResult pHitResult, InteractionHand hand, ItemStack maybeItem)
	{
		return false;
	}
	
	public void entityInside(Entity entity) {}
	
	public void onUnload() {}
	
	protected IItemHandler findContainer(ServerLevel level)
	{
		var sealHolderPos = seal.getSealPos().relative(seal.getSealDirection().getOpposite());
		IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, sealHolderPos, seal.getSealDirection());
		if(items != null) return items;
		for(Direction value : Direction.values())
		{
			items = level.getCapability(Capabilities.ItemHandler.BLOCK, sealHolderPos.relative(value), value.getOpposite());
			if(items != null) return items;
		}
		return null;
	}
	
	protected Map<BlockPos, IItemHandler> findAllContainers(ServerLevel level)
	{
		Map<BlockPos, IItemHandler> map = new HashMap<>();
		var sealHolderPos = seal.getSealPos().relative(seal.getSealDirection().getOpposite());
		IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, sealHolderPos, seal.getSealDirection());
		if(items != null) map.put(sealHolderPos, items);
		for(Direction value : Direction.values())
		{
			var pos = sealHolderPos.relative(value);
			items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, value.getOpposite());
			if(items != null) map.put(pos, items);
		}
		return map;
	}
	
	@Override
	public boolean isDoingWork()
	{
		return seal.tickCount() - lastWorkingTick < workTimeout;
	}
	
	public CompoundTag writeSyncData(HolderLookup.Provider provider)
	{
		return serializeNBT(provider);
	}
	
	public void readSyncData(HolderLookup.Provider provider, CompoundTag nbt)
	{
		deserializeNBT(provider, nbt);
	}
	
	public static void fromSealAndRange(PosCursor cursor, ISealEntity seal, int radius, int minYOffset, int maxYOffset)
	{
		Direction dir = seal.getSealDirection();
		BlockPos pos = seal.getSealPos();
		
		if(dir.getAxis().isVertical())
		{
			BlockPos min = pos.offset(-radius, 0, -radius);
			BlockPos max = pos.offset(radius, radius * dir.getStepY(), radius);
			cursor.setRange(min, max);
			return;
		}
		
		BlockPos center = pos.relative(dir, radius);
		
		BlockPos min = center.offset(
				-radius,
				minYOffset,
				-radius
		);
		
		BlockPos max = center.offset(
				radius,
				maxYOffset,
				radius
		);
		
		cursor.setRange(min, max);
	}
}