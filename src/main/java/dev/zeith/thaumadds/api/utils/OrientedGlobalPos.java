package dev.zeith.thaumadds.api.utils;

import net.minecraft.core.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record OrientedGlobalPos(@NotNull Direction dir, @NotNull GlobalPos globalPos)
{
	public ResourceKey<Level> dimension()
	{
		return globalPos.dimension();
	}
	
	public BlockPos pos()
	{
		return globalPos.pos();
	}
	
	public boolean valid()
	{
		return dir != null && globalPos != null && globalPos.pos() != null && globalPos.dimension() != null;
	}
	
	public static OrientedGlobalPos ofEntry(Map.Entry<GlobalPos, Direction> entry)
	{
		return new OrientedGlobalPos(entry.getValue(), entry.getKey());
	}
}