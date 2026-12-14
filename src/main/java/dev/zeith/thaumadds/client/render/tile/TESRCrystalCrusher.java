package dev.zeith.thaumadds.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.tile.TileCrystalCrusher;
import dev.zeith.thaumadds.init.GeometryTA;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammeranims.api.HammerAnimationsApi;
import org.zeith.hammeranims.api.geometry.event.RefreshStaleModelsEvent;
import org.zeith.hammeranims.api.geometry.model.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESRCrystalCrusher
		implements IBESR<TileCrystalCrusher>
{
	protected IGeometricModel model = IGeometricModel.EMPTY;
	
	protected final ResourceLocation texture = InfoTA.tx("block/crystal_crusher");
	protected final RenderData data;
	
	public TESRCrystalCrusher()
	{
		data = new RenderData();
		HammerAnimationsApi.EVENT_BUS.addListener(this::refreshModel);
	}
	
	public void refreshModel(RefreshStaleModelsEvent e)
	{
		model = GeometryTA.CRYSTAL_CRUSHER.createModel();
	}
	
	@Override
	public void render(TileCrystalCrusher entity, float partial, PoseStack poseStack, MultiBufferSource buffers, int lightCoords, int overlay)
	{
		model.applySystem(partial, entity.getAnimationSystem());
		poseStack.translate(0.5, 0, 0.5);
		model.renderModel(data.apply(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), lightCoords, overlay));
	}
}