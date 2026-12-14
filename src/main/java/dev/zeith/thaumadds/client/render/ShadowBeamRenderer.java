package dev.zeith.thaumadds.client.render;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.zeith.hammerlib.util.colors.ColorHelper;

import java.util.*;

@EventBusSubscriber(Dist.CLIENT)
public final class ShadowBeamRenderer
{
	private static final List<Beam> ACTIVE = new ArrayList<>();
	
	public static void add(Level level, List<Vec3> points, int color, int lifespan)
	{
		if(level.isClientSide())
			ACTIVE.add(new Beam(level, List.copyOf(points), level.getGameTime(), lifespan, color));
	}
	
	@SubscribeEvent
	public static void render(RenderLevelStageEvent event)
	{
		if(event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ACTIVE.isEmpty()) return;
		
		var world = event.getLevelRenderer().level;
		if(world == null)
		{
			ACTIVE.clear();
			return;
		}
		
		var cam = event.getCamera().getPosition();
		var poseStack = event.getPoseStack();
		poseStack.pushPose();
		poseStack.translate(-cam.x, -cam.y, -cam.z);
		var buffer = Minecraft.getInstance().renderBuffers().bufferSource();
		VertexConsumer lines = buffer.getBuffer(RenderType.lines());
		
		long now = world.getGameTime();
		float partialTime = event.getPartialTick().getGameTimeDeltaTicks();
		
		var lPose = poseStack.last();
		for(Iterator<Beam> iterator = ACTIVE.iterator(); iterator.hasNext(); )
		{
			Beam beam = iterator.next();
			float ticksExisted = Math.min((now - beam.createdGameTime) + partialTime, beam.lifespan);
			
			if(world != beam.level || ticksExisted >= beam.lifespan)
			{
				iterator.remove();
				continue;
			}
			
			int argb = beam.color();
			
			float red = ColorHelper.getRed(argb);
			float green = ColorHelper.getGreen(argb);
			float blue = ColorHelper.getBlue(argb);
			float alpha = ColorHelper.getAlpha(argb) * (1.0F - (now + partialTime - beam.createdGameTime) / (float) beam.lifespan);
			
			for(int i = 0, l = beam.points.size() - 1; i < l; i++)
			{
				Vec3 a = beam.points.get(i), b = beam.points.get(i + 1);
				Vec3 normal = b.subtract(a).normalize();
				lines.addVertex(lPose, (float) a.x, (float) a.y, (float) a.z).setColor(red, green, blue, alpha).setNormal(lPose, (float) normal.x, (float) normal.y, (float) normal.z);
				lines.addVertex(lPose, (float) b.x, (float) b.y, (float) b.z).setColor(red, green, blue, alpha).setNormal(lPose, (float) normal.x, (float) normal.y, (float) normal.z);
			}
		}
		
		buffer.endBatch(RenderType.lines());
		poseStack.popPose();
	}
	
	private record Beam(Level level, List<Vec3> points, long createdGameTime, int lifespan, int color)
	{
	}
}