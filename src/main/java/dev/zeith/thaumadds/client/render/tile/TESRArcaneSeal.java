package dev.zeith.thaumadds.client.render.tile;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.render.RenderTypesTA;
import dev.zeith.thaumadds.content.tile.TileArcaneSeal;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESRArcaneSeal
		implements IBESR<TileArcaneSeal>
{
	@Override
	public void render(TileArcaneSeal entity, float partial, PoseStack pose, MultiBufferSource buf, int lighting, int overlay)
	{
		pose.pushPose();
		rotateToDirection(entity.getSealDirection(), pose);
		
		float spin = entity.ticksExisted + partial;
		float offset = (Mth.sin(spin * 0.1F) + 1.0F) / 2.0F;
		
		int symbols = entity.maxSymbols();
		for(int i = 0; i < symbols; i++)
		{
			var aspect = entity.getSymbol(i).orElse(null);
			if(aspect == null) break;
			
			int mul = (i % 2) * 2 - 1;
			spin = (entity.ticksExisted + partial) / (i + 1);
			
			VertexConsumer output = buf.getBuffer(RenderTypesTA.entityTranslucentAdditiveBlur(InfoTA.tx("misc/seal_" + i)));
			renderSealPlane(
					mul * spin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					i == 0 ? 0.9F : i == 1 ? 1.01F : 1.0F, FastColor.ARGB32.opaque(aspect.value().color()), i * 0.01F - 0.46875F + offset * 0.01F
			);
		}
		
		var rt = entity.getRuntime();
		if(rt != null) for(var fx : rt.renders())
			fx.render(buf, pose, lighting, overlay, partial);
		
		pose.popPose();
	}
	
	public static void rotateToDirection(Direction direction, PoseStack stack)
	{
		stack.translate(0.5F, 0.5F, 0.5F);
		switch(direction)
		{
			case DOWN -> stack.mulPose(Axis.XP.rotationDegrees(180.0F));
			case NORTH -> stack.mulPose(Axis.XP.rotationDegrees(-90.0F));
			case SOUTH -> stack.mulPose(Axis.XP.rotationDegrees(90.0F));
			case WEST -> stack.mulPose(Axis.ZP.rotationDegrees(90.0F));
			case EAST -> stack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
			case UP -> {}
		}
		stack.translate(-0.5F, -0.5F, -0.5F);
	}
	
	public static void renderSealPlane(float spin, PoseStack pose, VertexConsumer buf, int lighting, int overlay, float radius, int color, float y)
	{
		pose.pushPose();
		pose.translate(0.5F, 0.501F, 0.5F);
		pose.mulPose(Axis.YP.rotation(spin * 0.01F));
		PoseStack.Pose last = pose.last();
		float half = radius * 0.5F;
		vertex(buf, last, -half, y, -half, 0.0F, 0.0F, lighting, overlay, color);
		vertex(buf, last, -half, y, half, 0.0F, 1.0F, lighting, overlay, color);
		vertex(buf, last, half, y, half, 1.0F, 1.0F, lighting, overlay, color);
		vertex(buf, last, half, y, -half, 1.0F, 0.0F, lighting, overlay, color);
		pose.popPose();
	}
	
	public static void renderSealPlaneMirrored(float spin, PoseStack pose, VertexConsumer buf, int lighting, int overlay, float radius, int color, float y)
	{
		pose.pushPose();
		pose.translate(0.5F, 0.501F, 0.5F);
		pose.mulPose(Axis.YP.rotation(spin * 0.01F));
		PoseStack.Pose last = pose.last();
		float half = radius * 0.5F;
		vertex(buf, last, -half, y, -half, 1.0F, 0.0F, lighting, overlay, color);
		vertex(buf, last, -half, y, half, 1.0F, 1.0F, lighting, overlay, color);
		vertex(buf, last, half, y, half, 0.0F, 1.0F, lighting, overlay, color);
		vertex(buf, last, half, y, -half, 0.0F, 0.0F, lighting, overlay, color);
		pose.popPose();
	}
	
	public static void renderSealPlane(float spin, PoseStack pose, VertexConsumer buf, int lighting, int overlay, float radius, int color, float y, int points)
	{
		if(points < 3)
			throw new IllegalArgumentException("A circle requires at least 3 points!");
		
		pose.pushPose();
		pose.translate(0.5F, 0.501F, 0.5F);
		pose.mulPose(Axis.YP.rotation(spin * 0.01F));
		
		PoseStack.Pose last = pose.last();
		
		float half = radius * 0.5F;
		
		for(int i = 0; i < points; i++)
		{
			float a0 = (float) (Math.PI * 2.0 * i / points);
			float a1 = (float) (Math.PI * 2.0 * (i + 1) / points);
			
			float x0 = (float) Math.cos(a0) * half;
			float z0 = (float) Math.sin(a0) * half;
			
			float x1 = (float) Math.cos(a1) * half;
			float z1 = (float) Math.sin(a1) * half;
			
			float u0 = x0 / radius + 0.5F;
			float u1 = x1 / radius + 0.5F;
			
			float v0 = z0 / radius + 0.5F;
			float v1 = z1 / radius + 0.5F;
			
			vertex(buf, last, 0.0F, y, 0.0F, 0.5F, 0.5F, lighting, overlay, color);
			vertex(buf, last, x1, y, z1, u1, v1, lighting, overlay, color);
			vertex(buf, last, x0, y, z0, u0, v0, lighting, overlay, color);
			vertex(buf, last, x0, y, z0, u0, v0, lighting, overlay, color);
		}
		
		pose.popPose();
	}
	
	public static void renderSealPlaneMirrored(float spin, PoseStack pose, VertexConsumer buf, int lighting, int overlay, float radius, int color, float y, int points)
	{
		if(points < 3)
			throw new IllegalArgumentException("A circle requires at least 3 points!");
		
		pose.pushPose();
		pose.translate(0.5F, 0.501F, 0.5F);
		pose.mulPose(Axis.YP.rotation(spin * 0.01F));
		
		PoseStack.Pose last = pose.last();
		
		float half = radius * 0.5F;
		
		for(int i = 0; i < points; i++)
		{
			float a0 = (float) (Math.PI * 2.0 * i / points);
			float a1 = (float) (Math.PI * 2.0 * (i + 1) / points);
			
			float x0 = (float) Math.cos(a0) * half;
			float z0 = (float) Math.sin(a0) * half;
			
			float x1 = (float) Math.cos(a1) * half;
			float z1 = (float) Math.sin(a1) * half;
			
			float u0 = 0.5F - x0 / radius;
			float u1 = 0.5F - x1 / radius;
			
			float v0 = z0 / radius + 0.5F;
			float v1 = z1 / radius + 0.5F;
			
			vertex(buf, last, 0.0F, y, 0.0F, 0.5F, 0.5F, lighting, overlay, color);
			vertex(buf, last, x1, y, z1, u1, v1, lighting, overlay, color);
			vertex(buf, last, x0, y, z0, u0, v0, lighting, overlay, color);
			vertex(buf, last, x0, y, z0, u0, v0, lighting, overlay, color);
		}
		
		pose.popPose();
	}
	
	public static void vertex(VertexConsumer buf, PoseStack.Pose pose, float x, float y, float z, float u, float v, int lighting, int overlay, int color)
	{
		buf.addVertex(pose.pose(), x, y, z)
		   .setColor(color)
		   .setUv(u, v)
		   .setOverlay(overlay)
		   .setLight(lighting)
		   .setNormal(pose, 0.0F, 1.0F, 0.0F);
	}
}