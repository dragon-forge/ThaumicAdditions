package dev.zeith.thaumadds.client.render;

import com.mojang.blaze3d.vertex.*;
import org.joml.*;

import java.lang.Math;

public class HypercubeRenderer
{
	private static final int[][] PLANES = {
			{0, 1}, // XY
			{0, 2}, // XZ
			{0, 3}, // XW
			{1, 2}, // YZ
			{1, 3}, // YW
			{2, 3}  // ZW
	};
	
	private static final int[][] CORNERS = {
			{-1, -1},
			{1, -1},
			{1, 1},
			{-1, 1}
	};
	
	/**
	 * Renders a perspective-projected 4D hypercube.
	 *
	 * @param consumer
	 * 		Vertex consumer (QUADS)
	 * @param poseStack
	 * 		Minecraft pose stack
	 * @param size
	 * 		Half-size of the hypercube
	 * @param rotation
	 * 		4D rotation angles in radians:
	 * 		XY, XZ, XW, YZ, YW, ZW
	 * @param distance
	 * 		4D projection distance (must be > size)
	 * @param u0
	 * 		Minimum texture U
	 * @param v0
	 * 		Minimum texture V
	 * @param u1
	 * 		Maximum texture U
	 * @param v1
	 * 		Maximum texture V
	 * @param color
	 * 		Vertex color
	 * @param light
	 * 		Packed light coordinates
	 * @param overlay
	 * 		Overlay coordinates
	 */
	public static void render(
			VertexConsumer consumer,
			PoseStack poseStack,
			float size,
			float[] rotation,
			float distance,
			float u0, float v0,
			float u1, float v1,
			int color,
			int light,
			int overlay
	)
	{
		if(distance <= size)
			throw new IllegalArgumentException("Projection distance must exceed hypercube size");
		
		if(rotation.length != 6)
			throw new IllegalArgumentException("Expected 6 rotation angles");
		
		// Generate all 16 vertices of the tesseract.
		Vector4f[] vertices = new Vector4f[16];
		
		for(int i = 0; i < 16; i++)
		{
			Vector4f v = new Vector4f(
					(i & 1) == 0 ? -size : size,
					(i & 2) == 0 ? -size : size,
					(i & 4) == 0 ? -size : size,
					(i & 8) == 0 ? -size : size
			);
			
			// Apply rotations in all six possible 4D planes.
			for(int p = 0; p < 6; p++)
				rotate(v, PLANES[p][0], PLANES[p][1], rotation[p]);
			
			// Perspective projection from 4D into 3D.
			float scale = distance / (distance - v.w);
			
			vertices[i] = new Vector4f(
					v.x * scale,
					v.y * scale,
					v.z * scale,
					0
			);
		}
		
		PoseStack.Pose pose = poseStack.last();
		
		// A square face is defined by fixing two coordinates.
		// There are C(4, 2) * 4 = 24 such faces.
		for(int a = 0; a < 4; a++)
		{
			for(int b = a + 1; b < 4; b++)
			{
				int c = 6 - a - b; // Not sufficient to identify both remaining axes.
				
				// Find the two unfixed axes.
				int[] free = new int[2];
				int fi = 0;
				
				for(int axis = 0; axis < 4; axis++)
				{
					if(axis != a && axis != b)
						free[fi++] = axis;
				}
				
				for(int sa : new int[] {-1, 1})
				{
					for(int sb : new int[] {-1, 1})
					{
						Vector3f[] face = new Vector3f[4];
						
						for(int corner = 0; corner < 4; corner++)
						{
							Vector4f v = new Vector4f();
							
							setComponent(v, a, sa * size);
							setComponent(v, b, sb * size);
							setComponent(v, free[0], CORNERS[corner][0] * size);
							setComponent(v, free[1], CORNERS[corner][1] * size);
							
							// Apply the same 4D rotations.
							for(int p = 0; p < 6; p++)
								rotate(v, PLANES[p][0], PLANES[p][1], rotation[p]);
							
							float scale = distance / (distance - v.w);
							
							face[corner] = new Vector3f(
									v.x * scale,
									v.y * scale,
									v.z * scale
							);
						}
						
						// Calculate the projected face normal.
						Vector3f normal = new Vector3f(face[1])
								.sub(face[0])
								.cross(
										new Vector3f(face[2]).sub(face[0])
								)
								.normalize();
						
						// Emit the quad.
						float[][] uv = {
								{u0, v1},
								{u1, v1},
								{u1, v0},
								{u0, v0}
						};
						
						for(int i = 0; i < 4; i++)
						{
							consumer.addVertex(
											pose.pose(),
											face[i].x,
											face[i].y,
											face[i].z
									)
							        .setColor(color)
							        .setUv(uv[i][0], uv[i][1])
							        .setOverlay(overlay)
							        .setLight(light)
							        .setNormal(pose, normal.x, normal.y, normal.z);
						}
					}
				}
			}
		}
	}
	
	/**
	 * Rotates a 4D vector around an arbitrary coordinate plane.
	 */
	private static void rotate(
			Vector4f v,
			int axisA,
			int axisB,
			float angle
	)
	{
		if(angle == 0)
			return;
		
		float cos = (float) Math.cos(angle);
		float sin = (float) Math.sin(angle);
		
		float a = getComponent(v, axisA);
		float b = getComponent(v, axisB);
		
		setComponent(v, axisA, a * cos - b * sin);
		setComponent(v, axisB, a * sin + b * cos);
	}
	
	private static float getComponent(Vector4f v, int axis)
	{
		return switch(axis)
		{
			case 0 -> v.x;
			case 1 -> v.y;
			case 2 -> v.z;
			case 3 -> v.w;
			default -> throw new IndexOutOfBoundsException(axis);
		};
	}
	
	private static void setComponent(Vector4f v, int axis, float value)
	{
		switch(axis)
		{
			case 0 -> v.x = value;
			case 1 -> v.y = value;
			case 2 -> v.z = value;
			case 3 -> v.w = value;
			default -> throw new IndexOutOfBoundsException(axis);
		}
	}
}