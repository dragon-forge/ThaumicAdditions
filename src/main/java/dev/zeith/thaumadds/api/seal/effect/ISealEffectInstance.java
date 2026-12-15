package dev.zeith.thaumadds.api.seal.effect;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.zeith.hammerlib.api.io.IAutoNBTSerializable;

public interface ISealEffectInstance
		extends IAutoNBTSerializable
{
	ISealEntity getSeal();
	
	default void updateClient() {}
	
	default void updateServer(ServerLevel level) {}
	
	default void dispose() {}
	
	default void entityInside(Entity entity) {}
	
	default void onUnload() {}
	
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
	
	static void fromSealAndRange(PosCursor cursor, ISealEntity seal, int radius)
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
		
		int dx = dir.getStepX();
		int dz = dir.getStepZ();
		
		BlockPos center = pos.relative(dir, radius);
		
		BlockPos min = center.offset(
				-radius,
				-2,
				-radius
		);
		
		BlockPos max = center.offset(
				radius,
				1,
				radius
		);
		
		cursor.setRange(min, max);
	}
}