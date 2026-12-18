package dev.zeith.thaumadds.api.seal;

import com.google.common.collect.*;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.seal.effect.client.*;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.api.io.ICompoundSerializable;
import org.zeith.hammerlib.util.java.Cast;

import java.util.*;

public record SealRuntime(
		ISealEntity seal,
		Holder<SealCombination> combination,
		@Unmodifiable Map<ResourceLocation, SealEffectInstance<?>> instances,
		@Unmodifiable List<SealEffectInstance<?>> instanceList,
		@Unmodifiable List<SealRenderer<?>> renders,
		@Unmodifiable List<IServerTickingSealInstance> serverTickers,
		@Unmodifiable List<IClientTickingSealInstance> clientTickers
)
		implements ICompoundSerializable, Iterable<SealEffectInstance<?>>
{
	@Nullable
	public <I extends SealEffectInstance<?>> I getInstance(SealEffectType<?> type, Class<I> expectedType)
	{
		return Cast.cast(instances.get(RegistriesTA.SEAL_EFFECT_TYPES.getKey(type)), expectedType);
	}
	
	public @NotNull MutableComponent getSealDescription()
	{
		SealDescriptionBuilder b = new SealDescriptionBuilder(combination.value().description(), new ArrayList<>());
		for(var i : this) i.populateDescription(this, b);
		return b.build();
	}
	
	public void dispose()
	{
		for(var i : instanceList)
			i.dispose();
	}
	
	public void onUnload()
	{
		for(var i : instanceList)
			i.onUnload();
	}
	
	public void entityInside(Entity entity)
	{
		for(var i : instanceList)
			i.entityInside(entity);
	}
	
	public void updateClient(Level level)
	{
		for(var i : clientTickers)
			i.updateClient(level);
	}
	
	public boolean updateServer(ServerLevel level)
	{
		boolean working = false;
		for(var inst : serverTickers)
		{
			inst.updateServer(level);
			if(inst.isDoingWork())
				working = true;
		}
		return working;
	}
	
	@Override
	public @NotNull Iterator<SealEffectInstance<?>> iterator()
	{
		return instanceList.iterator();
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = InstanceHelpers.newNBTCompound();
		for(var e : instances().entrySet())
		{
			var tag = e.getValue().serializeNBT(provider);
			if(!tag.isEmpty()) nbt.put(e.getKey().toString(), tag);
		}
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		for(var e : instances.entrySet())
		{
			var data = nbt.getCompound(e.getKey().toString());
			e.getValue().deserializeNBT(provider, data);
		}
	}
	
	public CompoundTag serializeUpdate(HolderLookup.Provider provider)
	{
		var nbt = InstanceHelpers.newNBTCompound();
		var effects = InstanceHelpers.newNBTCompound();
		for(var e : instances().entrySet())
			effects.put(e.getKey().toString(), e.getValue().writeSyncData(provider));
		nbt.put("Effects", effects);
		return nbt;
	}
	
	public void deserializeUpdate(HolderLookup.Provider provider, CompoundTag nbt)
	{
		var effects = nbt.getCompound("Effects");
		for(var e : instances.entrySet())
		{
			var data = effects.getCompound(e.getKey().toString());
			e.getValue().readSyncData(provider, data);
		}
	}
	
	@SuppressWarnings({"rawtypes", "unchecked"})
	public static SealRuntime create(ISealEntity entity, Holder<SealCombination> combination)
	{
		var combo = combination.value();
		final var client = entity.isClientSide();
		ImmutableMap.Builder<ResourceLocation, SealEffectInstance<?>> instances = ImmutableMap.builder();
		ImmutableList.Builder<SealEffectInstance<?>> instanceList = ImmutableList.builder();
		ImmutableList.Builder<SealRenderer<?>> renderList = ImmutableList.builder();
		
		ImmutableList.Builder<IClientTickingSealInstance> clientTickers = ImmutableList.builder();
		ImmutableList.Builder<IServerTickingSealInstance> serverTickers = ImmutableList.builder();
		
		for(var e : combo.effects().entrySet())
		{
			SealEffectHolder<?> holder = e.getValue();
			var instance = holder.createInstance(entity);
			instances.put(Objects.requireNonNull(RegistriesTA.SEAL_EFFECT_TYPES.getKey(e.getKey()), () -> "Unregistered seal effect type: " + e.getKey()), instance);
			instanceList.add(instance);
			if(client)
			{
				IClientSealRenderer renderer = holder.type().getRenderer();
				if(renderer != null) renderList.add(new SealRenderer(instance, renderer));
				if(instance instanceof IClientTickingSealInstance c)
					clientTickers.add(c);
			} else if(instance instanceof IServerTickingSealInstance s)
				serverTickers.add(s);
		}
		
		return new SealRuntime(entity, combination, instances.build(), instanceList.build(), renderList.build(), serverTickers.build(), clientTickers.build());
	}
}