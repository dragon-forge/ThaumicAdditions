package dev.zeith.thaumadds.client.render.entity;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.entity.EntityChester;
import dev.zeith.thaumadds.init.GeometryTA;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.zeith.hammeranims.core.client.render.entity.BedrockEntityRenderer;

public class RendererChester
		extends BedrockEntityRenderer<EntityChester>
{
	public static final ResourceLocation TEXTURE = InfoTA.tx("item/chester");
	
	public RendererChester(EntityRendererProvider.Context pContext)
	{
		super(pContext, GeometryTA.CHESTER, 0.4F);
	}
	
	@Override
	protected boolean shouldShowName(EntityChester pEntity)
	{
		return super.shouldShowName(pEntity)
				&& (pEntity.shouldShowName() || pEntity.hasCustomName() && pEntity == this.entityRenderDispatcher.crosshairPickEntity);
	}
	
	@Override
	public ResourceLocation getTextureLocation(EntityChester entity)
	{
		return TEXTURE;
	}
}