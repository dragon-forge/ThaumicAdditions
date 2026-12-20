package dev.zeith.thaumadds.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.model.ModelBlueWolf;
import dev.zeith.thaumadds.content.entity.EntityBlueWolf;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

public class RendererBlueWolf
		extends MobRenderer<EntityBlueWolf, ModelBlueWolf<EntityBlueWolf>>
{
	public static final ResourceLocation TEXTURE = InfoTA.tx("entity/blue_wolf");
	public static final ResourceLocation ANGRY_TEXTURE = InfoTA.tx("entity/blue_wolf_angry");
	
	public RendererBlueWolf(EntityRendererProvider.Context ctx)
	{
		super(ctx, ModelBlueWolf.create(), 0.5F);
	}
	
	@Override
	protected float getBob(EntityBlueWolf entity, float partialTicks)
	{
		return entity.getTailAngle();
	}
	
	@Override
	public void render(EntityBlueWolf entity, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light)
	{
		if(entity.isWet())
		{
			float f = entity.getWetShade(pt);
			this.model.setColor(FastColor.ARGB32.colorFromFloat(1.0F, f, f, f));
		}
		
		super.render(entity, yaw, pt, pose, buf, light);
		
		if(entity.isWet())
			this.model.setColor(-1);
	}
	
	@Override
	public ResourceLocation getTextureLocation(EntityBlueWolf entity)
	{
		return entity.isAngry() ? ANGRY_TEXTURE : TEXTURE;
	}
}