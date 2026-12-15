package dev.zeith.thaumadds.api.utils;

import net.minecraft.core.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.Map;

public record OrientedGlobalPos(Direction dir, GlobalPos globalPos)
{
	public ResourceKey<Level> dimension()
	{
		return globalPos.dimension();
	}
	
	public BlockPos pos()
	{
		return globalPos.pos();
	}
	
	public static OrientedGlobalPos ofEntry(Map.Entry<GlobalPos, Direction> entry)
	{
		return new OrientedGlobalPos(entry.getValue(), entry.getKey());
	}
}