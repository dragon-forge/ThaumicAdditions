package dev.zeith.thaumadds.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.render.RenderTypesTA;
import dev.zeith.thaumadds.content.entity.EntityMithminiteScythe;
import dev.zeith.thaumadds.init.GeometryTA;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.HammerAnimationsApi;
import org.zeith.hammeranims.api.geometry.event.RefreshStaleModelsEvent;
import org.zeith.hammeranims.api.geometry.model.*;

public class RendererMithminiteScythe
		extends EntityRenderer<EntityMithminiteScythe>
{
	private static final ResourceLocation TEXTURE = InfoTA.tx("entity/mithminite_scythe");
	
	protected IGeometricModel model = IGeometricModel.EMPTY;
	protected final RenderData data;
	
	public RendererMithminiteScythe(EntityRendererProvider.Context context)
	{
		super(context);
		shadowRadius = 0.0F;
		data = new RenderData();
		HammerAnimationsApi.EVENT_BUS.addListener(this::refreshModel);
	}
	
	public void refreshModel(RefreshStaleModelsEvent e)
	{
		model = GeometryTA.MITHMINITE_SCYTHE.createModel();
	}
	
	@Override
	public void render(@NotNull EntityMithminiteScythe pEntity, float pEntityYaw, float pPartialTicks, @NotNull PoseStack pMatrixStack, @NotNull MultiBufferSource pBuffer, int pPackedLight)
	{
		model.applySystem(pPartialTicks, pEntity.getAnimationSystem());
		data.alpha = pEntity.getAlpha(pPartialTicks);
		pMatrixStack.translate(0.5, 0, 0.5);
		model.renderModel(data.apply(pMatrixStack, pBuffer.getBuffer(RenderTypesTA.entityTranslucentAdditive(TEXTURE)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY));
	}
	
	@Override
	public ResourceLocation getTextureLocation(EntityMithminiteScythe entity)
	{
		return TEXTURE;
	}
}