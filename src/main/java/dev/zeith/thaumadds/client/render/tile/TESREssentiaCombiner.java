package dev.zeith.thaumadds.client.render.tile;

import com.leclowndu93150.thaumaturge.client.render.blockentity.JarRenderer;
import com.mojang.blaze3d.vertex.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.tile.TileEssentiaCombiner;
import dev.zeith.thaumadds.init.GeometryTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammeranims.api.HammerAnimationsApi;
import org.zeith.hammeranims.api.geometry.event.RefreshStaleModelsEvent;
import org.zeith.hammeranims.api.geometry.model.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESREssentiaCombiner
		implements IBESR<TileEssentiaCombiner>
{
	protected IGeometricModel model = IGeometricModel.EMPTY;
	
	protected final ResourceLocation texture = InfoTA.tx("block/essentia_combiner");
	protected final RenderData data;
	
	public static final float FLUID_MIN = 0.0F / 16.0F;
	public static final float FLUID_MAX = 5.9F / 16.0F;
	public static final float FLUID_BASE_Y = 0.0F / 16.0F;
	public static final float FLUID_MAX_HEIGHT = 5.9F / 16.0F;
	
	public TESREssentiaCombiner()
	{
		data = new RenderData();
		HammerAnimationsApi.EVENT_BUS.addListener(this::refreshModel);
	}
	
	public void refreshModel(RefreshStaleModelsEvent e)
	{
		model = GeometryTA.ESSENTIA_COMBINER.createModel();
	}
	
	@Override
	public void render(TileEssentiaCombiner entity, float partial, PoseStack poseStack, MultiBufferSource buffers, int lightCoords, int overlay)
	{
		model.applySystem(partial, entity.getAnimationSystem());
		poseStack.translate(0.5, 0, 0.5);
		model.renderModel(data.apply(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), lightCoords, overlay));
		
		var aspects = entity.getAspects();
		if(aspects.isEmpty()) return;
		
		poseStack.translate(-2.95F / 16.0F, 4.5 / 16.0F, -2.95F / 16.0F);
		
		int aspectColor = AspectUtil.getColor(aspects);
		var renderType = Sheets.translucentCullBlockSheet();
		
		float ratio = Math.min(1.0F, aspects.totalAmount() / 3.0F);
		float height = FLUID_BASE_Y + ratio * FLUID_MAX_HEIGHT;
		var sprite = JarRenderer.ANIMATED_GLOW_MATERIAL.sprite();
		
		VertexConsumer buffer = sprite.wrap(buffers.getBuffer(renderType));
		PoseStack.Pose pose = poseStack.last();
		
		// Bottom
		JarRenderer.addVertex(buffer, pose, FLUID_MIN, FLUID_BASE_Y + 0.55F / 16.0F, FLUID_MIN, FLUID_MIN, FLUID_MIN, aspectColor, lightCoords, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MAX, FLUID_BASE_Y + 0.55F / 16.0F, FLUID_MIN, FLUID_MAX, FLUID_MIN, aspectColor, lightCoords, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MAX, FLUID_BASE_Y + 0.55F / 16.0F, FLUID_MAX, FLUID_MAX, FLUID_MAX, aspectColor, lightCoords, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MIN, FLUID_BASE_Y + 0.55F / 16.0F, FLUID_MAX, FLUID_MIN, FLUID_MAX, aspectColor, lightCoords, 0.0F, -1.0F, 0.0F);
		
		// Top
		JarRenderer.addVertex(buffer, pose, FLUID_MIN, height, FLUID_MIN, FLUID_MIN, FLUID_MIN, aspectColor, lightCoords, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MIN, height, FLUID_MAX, FLUID_MIN, FLUID_MAX, aspectColor, lightCoords, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MAX, height, FLUID_MAX, FLUID_MAX, FLUID_MAX, aspectColor, lightCoords, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, FLUID_MAX, height, FLUID_MIN, FLUID_MAX, FLUID_MIN, aspectColor, lightCoords, 0.0F, 1.0F, 0.0F);
		
		// Sides
		JarRenderer.fluidQuadSide(buffer, pose, FLUID_MIN, FLUID_MIN, FLUID_MIN, FLUID_MAX, height, aspectColor, lightCoords, -1.0F, 0.0F, 0.0F);
		JarRenderer.fluidQuadSide(buffer, pose, FLUID_MAX, FLUID_MAX, FLUID_MAX, FLUID_MIN, height, aspectColor, lightCoords, 1.0F, 0.0F, 0.0F);
		JarRenderer.fluidQuadSide(buffer, pose, FLUID_MAX, FLUID_MIN, FLUID_MIN, FLUID_MIN, height, aspectColor, lightCoords, 0.0F, 0.0F, -1.0F);
		JarRenderer.fluidQuadSide(buffer, pose, FLUID_MIN, FLUID_MAX, FLUID_MAX, FLUID_MAX, height, aspectColor, lightCoords, 0.0F, 0.0F, 1.0F);
	}
}