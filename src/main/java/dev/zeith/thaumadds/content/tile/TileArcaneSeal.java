package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.api.utils.FixedSizeList;
import dev.zeith.thaumadds.compat.base.ISubLevelCheckerAbility;
import dev.zeith.thaumadds.content.block.BlockArcaneSeal;
import dev.zeith.thaumadds.net.S2CPacketSyncQuery;
import dev.zeith.thaumadds.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.QueryWorld;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.net.Network;
import org.zeith.hammerlib.net.properties.*;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

public class TileArcaneSeal
		extends TileSyncableTickable
		implements ITintedTile, ISealEntity
{
	protected final List<Holder<IAspect>> symbols = new FixedSizeList<>(maxSymbols());
	protected OptionalInt dye = OptionalInt.empty();
	protected boolean isUnloading = false;
	protected boolean isBeingRemoved = false;
	
	protected SealRuntime runtime;
	protected CompoundTag pendingRuntimeTag, pendingSyncTag;
	protected Holder<SealCombination> lastCombination;
	
	protected final PropertyBool isWorking = new PropertyBool();
	public final PropertyUUID owner = new PropertyUUID();
	
	protected boolean queryChanged;
	
	protected final QuerySerializable query = new QuerySerializable(this, () -> queryChanged = true);
	
	protected Boolean inSubLevel;
	
	public TileArcaneSeal(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		dispatcher.registerProperty("working", isWorking);
		dispatcher.registerProperty("owner", owner);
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
	
	@Override
	public void update()
	{
		setupQuery();
		if(atTickRate(100))
			refreshRuntime(registryAccess(), false);
	}
	
	@Override
	public void clientTick()
	{
		update();
		
		if(runtime != null)
			runtime.updateClient(level);
	}
	
	@Override
	public void serverTick()
	{
		update();
		
		if(queryChanged)
		{
			setChanged();
			Network.sendToTracking(this, new S2CPacketSyncQuery(worldPosition, query.serializeNBT(registryAccess())));
		}
		
		if(owner.get() == null && level instanceof ServerLevel sl)
		{
			var rp = sl.getNearestPlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), -1.0, Entity::isAlive);
			if(rp != null) owner.set(rp.getGameProfile().getId());
		}
		
		if(runtime != null && level instanceof ServerLevel sl) isWorking.setBool(runtime.updateServer(sl));
		else isWorking.setBool(false);
	}
	
	public void acceptQuery(CompoundTag tag)
	{
		query.deserializeNBT(registryAccess(), tag);
	}
	
	@Override
	public void onChunkUnloaded()
	{
		isUnloading = true;
		if(runtime != null) runtime.onUnload();
		super.onChunkUnloaded();
	}
	
	@Override
	public void setRemoved()
	{
		super.setRemoved();
		isBeingRemoved = true;
		if(!isUnloading) setRuntime(null);
	}
	
	public void refreshRuntime(@NotNull RegistryAccess regs, boolean isLoading)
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
				combo = SealCombination.find(symbols, regs).orElse(null);
		}
		
		if(combo == null || !combo.isBound())
		{
			setRuntime(null);
			setChanged();
			return;
		}
		
		boolean changed = false;
		
		if(setupQuery() && (runtime == null || !runtime.combination().equals(combo)))
		{
			setRuntime(SealRuntime.create(this, combo));
			changed = true;
		}
		
		if(pendingRuntimeTag != null && runtime != null)
		{
			runtime.deserializeNBT(regs, pendingRuntimeTag);
			pendingRuntimeTag = null;
			changed = true;
		}
		
		if(pendingSyncTag != null && runtime != null)
		{
			runtime.deserializeUpdate(regs, pendingSyncTag);
			pendingSyncTag = null;
			changed = true;
		}
		
		if(changed && !isLoading) setChanged();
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
	protected void applyImplicitComponents(DataComponentInput pComponentInput)
	{
		super.applyImplicitComponents(pComponentInput);
		var dye = pComponentInput.get(DataComponents.DYED_COLOR);
		if(dye != null) this.dye = OptionalInt.of(dye.rgb());
		else this.dye = OptionalInt.empty();
	}
	
	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder pComponents)
	{
		super.collectImplicitComponents(pComponents);
		if(this.dye.isPresent())
			pComponents.set(DataComponents.DYED_COLOR, new DyedItemColor(this.dye.getAsInt(), true));
	}
	
	@Override
	public int getTint(int tintLayer)
	{
		return tintLayer == 1 ? FastColor.ARGB32.opaque(dye.orElse(BlockArcaneSeal.DEFAULT_DYE_COLOR)) : 0xFFFFFFFF;
	}
	
	@Override
	public Level getSealLevel()
	{
		return level;
	}
	
	@Override
	public BlockPos getSealPos()
	{
		return getBlockPos();
	}
	
	@Override
	public boolean isWorking()
	{
		return isWorking.getBoolean();
	}
	
	@Override
	public Direction getSealDirection()
	{
		return getBlockState().getValue(BlockStateProperties.FACING);
	}
	
	@Override
	public @Range(from = 0, to = 15) int getEmittedRedstoneSignal()
	{
		return getBlockState().getValue(BlockStateProperties.POWER);
	}
	
	@Override
	public void setEmittedRedstoneSignal(@Range(from = 0, to = 15) int strength)
	{
		if(isUnloading || isBeingRemoved) return;
		var st = getBlockState();
		level.setBlockAndUpdate(worldPosition, st.setValue(BlockStateProperties.POWER, Mth.clamp(strength, 0, 15)));
		level.updateNeighborsAt(worldPosition, st.getBlock());
		level.updateNeighborsAt(worldPosition.relative(st.getValue(FACING).getOpposite()), st.getBlock());
	}
	
	@Override
	public void sealChanged(boolean syncToClients)
	{
		setChanged();
		if(syncToClients) sync();
	}
	
	@Override
	public boolean inSubLevel()
	{
		if(inSubLevel == null) inSubLevel = level != null && ISubLevelCheckerAbility.isInSubLevel(level, worldPosition);
		return inSubLevel;
	}
	
	@Override
	public @NotNull QuerySerializable getSealQuery()
	{
		return query;
	}
	
	@Override
	public int tickCount()
	{
		return ticksExisted;
	}
	
	@Override
	public @Nullable SealRuntime getRuntime()
	{
		if(pendingRuntimeTag != null && runtime == null && level != null)
			refreshRuntime(level.registryAccess(), true);
		return runtime;
	}
	
	@Override
	public @Nullable UUID getOwner()
	{
		return owner.get();
	}
	
	@Override
	public int maxSymbols()
	{
		return 3;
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
		refreshRuntime(registryAccess(), false);
		setChanged();
		sync();
		return prev;
	}
	
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider)
	{
		var nbt = InstanceHelpers.newNBTCompound();
		for(int i = 0; i < symbols.size(); i++) AspectUtil.writeAspect(nbt, "Sym_" + i, symbols.get(i));
		if(dye.isPresent()) nbt.putInt("Dye", dye.getAsInt());
		if(runtime != null) nbt.put("Runtime", runtime.serializeUpdate(provider));
		return nbt;
	}
	
	@Override
	public void handleUpdateTag(CompoundTag nbt, HolderLookup.Provider provider)
	{
		for(int i = 0; i < symbols.size(); i++)
			symbols.set(i, AspectUtil.readAspect(nbt, "Sym_" + i, provider));
		this.dye = nbt.contains("Dye", Tag.TAG_INT) ? OptionalInt.of(nbt.getInt("Dye")) : OptionalInt.empty();
		
		if(nbt.contains("Runtime", Tag.TAG_COMPOUND))
			pendingSyncTag = nbt.getCompound("Runtime");
		
		if(provider instanceof RegistryAccess regs) refreshRuntime(regs, true);
		else if(level != null) refreshRuntime(level.registryAccess(), true);
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		var qd = query.serializeNBT(provider);
		if(!qd.isEmpty()) nbt.put("Query", qd);
		for(int i = 0; i < symbols.size(); i++) AspectUtil.writeAspect(nbt, "Sym_" + i, symbols.get(i));
		if(dye.isPresent()) nbt.putInt("Dye", dye.getAsInt());
		if(runtime != null)
		{
			nbt.put("Runtime", runtime.serializeNBT(provider));
			nbt.putString("Combination", runtime.combination().getKey().location().toString());
		}
		if(owner.get() != null) nbt.putUUID("Owner", owner.get());
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		for(int i = 0; i < symbols.size(); i++)
			symbols.set(i, AspectUtil.readAspect(nbt, "Sym_" + i, provider));
		this.dye = nbt.contains("Dye", Tag.TAG_INT) ? OptionalInt.of(nbt.getInt("Dye")) : OptionalInt.empty();
		setRuntime(null);
		
		query.deserializeNBT(provider, nbt.getCompound("Query"));
		
		if(nbt.contains("Combination", Tag.TAG_STRING))
		{
			var loc = Resources.locationOrNull(nbt.getString("Combination"));
			if(loc != null)
				this.lastCombination = provider.holder(ResourceKey.create(SealCombination.REGISTRY_KEY, loc)).orElse(null);
		}
		
		if(nbt.contains("Runtime", Tag.TAG_COMPOUND))
		{
			pendingRuntimeTag = nbt.getCompound("Runtime");
			if(provider instanceof RegistryAccess regs) refreshRuntime(regs, true);
			else if(level != null) refreshRuntime(level.registryAccess(), true);
		}
		
		if(nbt.hasUUID("Owner"))
			this.owner.set(nbt.getUUID("Owner"));
		else
			this.owner.set(null);
		
		super.readNBT(nbt, provider);
	}
}