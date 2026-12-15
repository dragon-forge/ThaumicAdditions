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
			renderSealSymbol(
					mul * spin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					i == 0 ? 0.9F : i == 1 ? 1.01F : 1.0F, FastColor.ARGB32.opaque(aspect.value().color()), i * 0.01F - 0.46875F + offset * 0.01F
			);
		}
		
		// TODO: add seal instance rendering
		
		pose.popPose();
	}
	
	public static void rotateToDirection(Direction direction, PoseStack stack)
	{
		stack.translate(0.5F, 0.5F, 0.5F);
		switch(direction)
		{
			case DOWN -> stack.mulPose(Axis.XP.rotationDegrees(180F));
			case NORTH -> stack.mulPose(Axis.XP.rotationDegrees(-90F));
			case SOUTH -> stack.mulPose(Axis.XP.rotationDegrees(90F));
			case WEST -> stack.mulPose(Axis.ZP.rotationDegrees(90F));
			case EAST -> stack.mulPose(Axis.ZP.rotationDegrees(-90F));
			case UP -> {}
		}
		stack.translate(-0.5F, -0.5F, -0.5F);
	}
	
	public static void renderSealSymbol(float spin, PoseStack pose, VertexConsumer buf, int lighting, int overlay, float radius, int color, float y)
	{
		pose.pushPose();
		pose.translate(0.5F, 0.501F, 0.5F);
		pose.mulPose(Axis.YP.rotation(spin * 0.01F));
		PoseStack.Pose last = pose.last();
		float half = radius * 0.5F;
		vertex(buf, last, -half, y, -half, 0F, 0F, lighting, overlay, color);
		vertex(buf, last, -half, y, half, 0F, 1F, lighting, overlay, color);
		vertex(buf, last, half, y, half, 1F, 1F, lighting, overlay, color);
		vertex(buf, last, half, y, -half, 1F, 0F, lighting, overlay, color);
		pose.popPose();
	}
	
	private static void vertex(VertexConsumer buf, PoseStack.Pose pose, float x, float y, float z, float u, float v, int lighting, int overlay, int color)
	{
		buf.addVertex(pose.pose(), x, y, z)
		   .setColor(color)
		   .setUv(u, v)
		   .setOverlay(overlay)
		   .setLight(lighting)
		   .setNormal(pose, 0F, 1F, 0F);
	}
}