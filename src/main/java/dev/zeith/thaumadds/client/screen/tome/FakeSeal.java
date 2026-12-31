package dev.zeith.thaumadds.client.screen.tome;

import com.google.common.util.concurrent.Runnables;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.api.utils.FixedSizeList;
import dev.zeith.thaumadds.util.QuerySerializable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.QueryWorld;

import java.util.*;

public class FakeSeal
		implements ISealEntity
{
	protected final Level level;
	protected final int maxSymbols;
	
	protected final List<Holder<IAspect>> symbols;
	protected final QuerySerializable query = new QuerySerializable(this, Runnables.doNothing());
	
	protected SealRuntime runtime;
	protected Holder<SealCombination> lastCombination;
	
	public FakeSeal(int maxSymbols, Level level)
	{
		this.maxSymbols = maxSymbols;
		this.level = level;
		symbols = new FixedSizeList<>(maxSymbols);
	}
	
	public @UnmodifiableView List<Holder<IAspect>> getSymbols()
	{
		return Collections.unmodifiableList(symbols);
	}
	
	protected boolean setupQuery()
	{
		if(query.isLoaded()) return true;
		if(level != null)
		{
			QueryWorld.registerWorldVariables(query, level, query::setVariable);
			query.register(level);
			query.setLoaded(true);
			return true;
		}
		return false;
	}
	
	public void refreshRuntime()
	{
		Holder<SealCombination> combo;
		if(symbols.getFirst() == null) combo = null;
		else
		{
			var smb = SealCombination.boundOnly(symbols);
			if(lastCombination != null && lastCombination.isBound() && lastCombination.value().matches(smb))
				combo = lastCombination;
			else if(runtime != null && runtime.combination().value().matches(smb))
				combo = runtime.combination();
			else
				combo = SealCombination.find(symbols, level.registryAccess()).orElse(null);
		}
		
		if(combo == null || !combo.isBound())
		{
			setRuntime(null);
			return;
		}
		
		if(setupQuery() && (runtime == null || !runtime.combination().equals(combo)))
			setRuntime(SealRuntime.create(this, combo));
	}
	
	protected void setRuntime(SealRuntime runtime)
	{
		if(this.runtime != null && this.runtime != runtime)
		{
			this.runtime.dispose();
			this.query.unregisterFunctions();
			setEmittedRedstoneSignal(0);
		}
		
		if(runtime != null)
		{
			var reg = query.registerAllFunctions();
			for(SealEffectInstance<?> i : runtime)
				i.registerGlobalFunctions(reg);
		}
		
		this.runtime = runtime;
		this.lastCombination = runtime != null ? runtime.combination() : null;
	}
	
	@Override
	public boolean inSubLevel()
	{
		return false;
	}
	
	@Override
	public @NotNull QuerySerializable getSealQuery()
	{
		return query;
	}
	
	@Override
	public int tickCount()
	{
		return 0;
	}
	
	@Override
	public @Nullable SealRuntime getRuntime()
	{
		return runtime;
	}
	
	@Override
	public @Nullable UUID getOwner()
	{
		return Minecraft.getInstance().getGameProfile().getId();
	}
	
	@Override
	public int maxSymbols()
	{
		return maxSymbols;
	}
	
	@Override
	public Level getSealLevel()
	{
		return level;
	}
	
	@Override
	public BlockPos getSealPos()
	{
		return BlockPos.ZERO;
	}
	
	@Override
	public boolean isWorking()
	{
		return false;
	}
	
	@Override
	public Direction getSealDirection()
	{
		return Direction.UP;
	}
	
	@Override
	public @Range(from = 0, to = 15) int getEmittedRedstoneSignal()
	{
		return 0;
	}
	
	@Override
	public void setEmittedRedstoneSignal(@Range(from = 0, to = 15) int strength)
	{
	}
	
	@Override
	public void sealChanged(boolean syncToClients)
	{
	}
	
	@Override
	public Optional<Holder<IAspect>> getSymbol(int index)
	{
		return index >= 0 && index < symbols.size() ? Optional.ofNullable(symbols.get(index)) : Optional.empty();
	}
	
	@Override
	public Optional<Holder<IAspect>> setSymbol(int index, @Nullable Holder<IAspect> symbol)
	{
		if(index < 0 || index >= symbols.size())
			return Optional.empty();
		var prev = getSymbol(index);
		if(Objects.equals(prev.orElse(null), symbol)) return prev;
		symbols.set(index, symbol);
		return prev;
	}
}