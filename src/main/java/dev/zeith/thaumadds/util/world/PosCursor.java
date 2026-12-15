package dev.zeith.thaumadds.util.world;

import net.minecraft.core.*;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.INBTSerializable;

public class PosCursor
		implements INBTSerializable<IntArrayTag>
{
	private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
	
	public int minX, minY, minZ, maxX, maxY, maxZ, index;
	
	public int xSize, ySize, zSize, volume;
	
	public Direction.Axis primaryAxis = Direction.Axis.X;
	public Direction.Axis secondaryAxis = Direction.Axis.Y;
	public Direction.Axis tertiaryAxis = Direction.Axis.Z;
	
	public AABB boundary()
	{
		return new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
	}
	
	private Direction.Axis calcTertiaryAxis()
	{
		for(Direction.Axis axis : Direction.Axis.values())
			if(axis != primaryAxis && axis != secondaryAxis)
				return axis;
		throw new IllegalStateException("Primary and secondary axes must differ!");
	}
	
	public void setAxes(Direction.Axis primary, Direction.Axis secondary)
	{
		if(primary == secondary)
			throw new IllegalArgumentException("Axes must be different!");
		
		this.primaryAxis = primary;
		this.secondaryAxis = secondary;
		this.tertiaryAxis = calcTertiaryAxis();
		resetCursor();
	}
	
	public void setRange(BlockPos min, BlockPos max)
	{
		setRange(
				min.getX(), min.getY(), min.getZ(),
				max.getX(), max.getY(), max.getZ()
		);
	}
	
	public void setRange(int pMinX, int pMinY, int pMinZ, int pMaxX, int pMaxY, int pMaxZ)
	{
		int prevMinX = this.minX;
		int prevMinY = this.minY;
		int prevMinZ = this.minZ;
		int prevMaxX = this.maxX;
		int prevMaxY = this.maxY;
		int prevMaxZ = this.maxZ;
		
		this.minX = Math.min(pMinX, pMaxX);
		this.minY = Math.min(pMinY, pMaxY);
		this.minZ = Math.min(pMinZ, pMaxZ);
		this.maxX = Math.max(pMinX, pMaxX);
		this.maxY = Math.max(pMinY, pMaxY);
		this.maxZ = Math.max(pMinZ, pMaxZ);
		
		if(prevMinX != this.minX || prevMinY != this.minY || prevMinZ != this.minZ
				|| prevMaxX != this.maxX || prevMaxY != this.maxY || prevMaxZ != this.maxZ
		) resetCursor();
	}
	
	public void resetCursor()
	{
		this.xSize = maxX - minX + 1;
		this.ySize = maxY - minY + 1;
		this.zSize = maxZ - minZ + 1;
		this.volume = xSize * ySize * zSize;
		this.index = 0;
	}
	
	private int getMin(Direction.Axis axis)
	{
		return switch(axis)
		{
			case X -> minX;
			case Y -> minY;
			case Z -> minZ;
		};
	}
	
	private int getSize(Direction.Axis axis)
	{
		return switch(axis)
		{
			case X -> xSize;
			case Y -> ySize;
			case Z -> zSize;
		};
	}
	
	public BlockPos next()
	{
		int primarySize = getSize(primaryAxis);
		int secondarySize = getSize(secondaryAxis);
		
		int i = index;
		
		int primary = i % primarySize;
		i /= primarySize;
		
		int secondary = i % secondarySize;
		i /= secondarySize;
		
		int tertiaryIndex = i;
		
		index++;
		if(index >= volume) index = 0;
		
		int x = minX;
		int y = minY;
		int z = minZ;
		
		switch(primaryAxis)
		{
			case X -> x += primary;
			case Y -> y += primary;
			case Z -> z += primary;
		}
		
		switch(secondaryAxis)
		{
			case X -> x += secondary;
			case Y -> y += secondary;
			case Z -> z += secondary;
		}
		
		switch(tertiaryAxis)
		{
			case X -> x += tertiaryIndex;
			case Y -> y += tertiaryIndex;
			case Z -> z += tertiaryIndex;
		}
		
		return cursor.set(x, y, z);
	}
	
	@Override
	public IntArrayTag serializeNBT(HolderLookup.Provider provider)
	{
		return new IntArrayTag(new int[] {minX, minY, minZ, maxX, maxY, maxZ, index});
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, IntArrayTag nbt)
	{
		if(nbt.size() != 7) return;
		int[] data = nbt.getAsIntArray();
		setRange(data[0], data[1], data[2], data[3], data[4], data[5]);
		this.index = data[6];
	}
}