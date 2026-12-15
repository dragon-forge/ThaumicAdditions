package dev.zeith.thaumadds.api.seal.effect;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.zeith.hammerlib.api.io.IAutoNBTSerializable;

public interface ISealEffectInstance
		extends IAutoNBTSerializable
{
	default void update() {}
	
	default void dispose() {}
	
	default void entityInside(Entity entity) {}
	
	default boolean isDoingWork()
	{
		return false;
	}
	
	default CompoundTag writeSyncData(HolderLookup.Provider provider)
	{
		return serializeNBT(provider);
	}
	
	default void readSyncData(HolderLookup.Provider provider, CompoundTag nbt)
	{
		deserializeNBT(provider, nbt);
	}
}