package dev.zeith.thaumadds.client.render.tile;

import com.mojang.blaze3d.vertex.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.tile.TileAuraCharger;
import dev.zeith.thaumadds.init.GeometryTA;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammeranims.api.HammerAnimationsApi;
import org.zeith.hammeranims.api.geometry.event.RefreshStaleModelsEvent;
import org.zeith.hammeranims.api.geometry.model.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESRAuraCharger
		implements IBESR<TileAuraCharger>
{
	protected IGeometricModel model = IGeometricModel.EMPTY;
	
	protected final ResourceLocation texture = InfoTA.tx("block/aura_charger");
	protected final RenderData data;
	
	public TESRAuraCharger()
	{
		data = new RenderData();
		HammerAnimationsApi.EVENT_BUS.addListener(this::refreshModel);
	}
	
	public void refreshModel(RefreshStaleModelsEvent e)
	{
		model = GeometryTA.AURA_CHARGER.createModel();
	}
	
	@Override
	public void render(TileAuraCharger entity, float partial, PoseStack poseStack, MultiBufferSource buffers, int lightCoords, int overlay)
	{
		model.applySystem(partial, entity.getAnimationSystem());
		poseStack.translate(0.5, 0, 0.5);
		model.renderModel(data.apply(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)), lightCoords, overlay));
	}
}