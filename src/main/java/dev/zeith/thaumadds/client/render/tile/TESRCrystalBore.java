package dev.zeith.thaumadds.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.tile.TileCrystalBore;
import dev.zeith.thaumadds.init.GeometryTA;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammeranims.api.HammerAnimationsApi;
import org.zeith.hammeranims.api.geometry.event.RefreshStaleModelsEvent;
import org.zeith.hammeranims.api.geometry.model.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESRCrystalBore
		implements IBESR<TileCrystalBore>
{
	protected static final ResourceLocation TEXTURE = InfoTA.tx("block/crystal_bore");
	protected IGeometricModel model = IGeometricModel.EMPTY;
	
	protected final RenderData data;
	
	public TESRCrystalBore()
	{
		data = new RenderData();
		HammerAnimationsApi.EVENT_BUS.addListener(this::refreshModel);
	}
	
	public void refreshModel(RefreshStaleModelsEvent e)
	{
		model = GeometryTA.CRYSTAL_BORE.createModel();
	}
	
	@Override
	public void render(TileCrystalBore entity, float partial, PoseStack poseStack, MultiBufferSource buffers, int lightCoords, int overlay)
	{
		model.applySystem(partial, entity.getAnimationSystem());
		poseStack.translate(0.5, 0, 0.5);
		model.renderModel(data.apply(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), lightCoords, overlay));
	}
}