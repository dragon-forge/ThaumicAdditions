package dev.zeith.thaumadds.api.seal;

import com.google.common.collect.*;
import dev.zeith.thaumadds.api.seal.display.ISealDisplay;
import dev.zeith.thaumadds.api.seal.effect.ISealEffectInstance;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.api.io.ICompoundSerializable;

import java.util.*;

public record SealRuntime(
		ISealEntity seal,
		Holder<SealCombination> combination,
		@Unmodifiable Map<ResourceLocation, ISealEffectInstance> instances,
		@Unmodifiable List<ISealEffectInstance> instanceList,
		@Nullable ISealDisplay display
)
		implements ICompoundSerializable, Iterable<ISealEffectInstance>
{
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
	
	public void updateClient()
	{
		for(var i : instanceList)
			i.updateClient();
	}
	
	public boolean updateServer(ServerLevel level)
	{
		boolean working = false;
		for(ISealEffectInstance inst : instanceList)
		{
			inst.updateServer(level);
			if(inst.isDoingWork())
				working = true;
		}
		return working;
	}
	
	@Override
	public @NotNull Iterator<ISealEffectInstance> iterator()
	{
		return instanceList.iterator();
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = InstanceHelpers.newNBTCompound();
		var effects = InstanceHelpers.newNBTCompound();
		for(var e : instances().entrySet())
		{
			var tag = e.getValue().serializeNBT(provider);
			if(!tag.isEmpty()) effects.put(e.getKey().toString(), tag);
		}
		if(!effects.isEmpty())
			nbt.put("Effects", effects);
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		var effects = nbt.getCompound("Effects");
		for(var e : instances.entrySet())
		{
			var data = effects.getCompound(e.getKey().toString());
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
	
	public static SealRuntime create(ISealEntity entity, Holder<SealCombination> combination)
	{
		var combo = combination.value();
		ImmutableMap.Builder<ResourceLocation, ISealEffectInstance> instances = ImmutableMap.builder();
		ImmutableList.Builder<ISealEffectInstance> instanceList = ImmutableList.builder();
		for(var e : combo.effects().entrySet())
		{
			var instance = e.getValue().createInstance(entity);
			instances.put(RegistriesTA.SEAL_EFFECT_TYPES.getKey(e.getKey()), instance);
			instanceList.add(instance);
		}
		return new SealRuntime(entity, combination, instances.build(), instanceList.build(), combo.display().orElse(null));
	}
}