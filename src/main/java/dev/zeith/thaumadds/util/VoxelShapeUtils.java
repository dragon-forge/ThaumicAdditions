package dev.zeith.thaumadds.util;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.*;
import org.zeith.hammerlib.util.mcf.shapes.ShapeUtils;

public final class VoxelShapeUtils
{
	public static VoxelShape[] createShapesFromUp(VoxelShape upShape)
	{
		VoxelShape[] shapes = new VoxelShape[6];
		shapes[Direction.UP.ordinal()] = upShape;
		shapes[Direction.DOWN.ordinal()] = createDownFromUp(upShape);
		var north = createNorthFromUp(upShape);
		for(Direction value : Direction.Plane.HORIZONTAL)
			shapes[value.ordinal()] = ShapeUtils.rotateNorthShape(north, value);
		return shapes;
	}
	
	private static VoxelShape createDownFromUp(VoxelShape shape)
	{
		return ShapeUtils.join(shape.toAabbs().stream().map(box ->
		{
			double minX, minY, minZ, maxX, maxY, maxZ;
			minX = box.minX; maxX = box.maxX;
			minY = 1 - box.maxY; maxY = 1 - box.minY;
			minZ = 1 - box.maxZ; maxZ = 1 - box.minZ;
			return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
		}));
	}
	
	private static VoxelShape createNorthFromUp(VoxelShape shape)
	{
		return ShapeUtils.join(shape.toAabbs().stream().map(box ->
		{
			double minX, minY, minZ, maxX, maxY, maxZ;
			minX = box.minX; maxX = box.maxX;
			minY = box.minZ; maxY = box.maxZ;
			minZ = 1 - box.maxY; maxZ = 1 - box.minY;
			return Shapes.box(minX, minY, minZ, maxX, maxY, maxZ);
		}));
	}
}