package dev.zeith.thaumadds.client.render.seal;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import dev.zeith.thaumadds.api.utils.OrientedGlobalPos;
import dev.zeith.thaumadds.client.render.RenderTypesTA;
import dev.zeith.thaumadds.client.render.tile.TESRArcaneSeal;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPortal;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import org.zeith.hammerlib.client.render.VirtualWorldRenderer;
import org.zeith.hammerlib.util.world.VirtualWorld;

import java.lang.Math;
import java.util.function.Supplier;

public class PortalSealRenderer
		implements IClientSealRenderer<SealEffectPortal>
{
	public static final ResourceLocation PORTAL_OPAQUE = InfoTA.tx("misc/portal_opaque");
	public static final ResourceLocation PORTAL_SEETHROUGH = InfoTA.tx("misc/portal_seethrough");
	public static final ResourceLocation PORTAL_WORLD_VIEW_TEXTURE = InfoTA.tx("dynamic/world_view");
	
	protected VirtualWorld currentWorld;
	protected final Supplier<TextureTarget> portalViewTarget = Suppliers.memoize(() ->
	{
		var tx = new TextureTarget(1024, 1024, true, Minecraft.ON_OSX);
		tx.enableStencil();
		return tx;
	});
	protected boolean worldTextureRegistered;
	protected final VirtualWorldRenderer renderer = new VirtualWorldRenderer()
	{
		@Override
		public VirtualWorld getWorld()
		{
			return currentWorld;
		}
	};
	
	@Override
	public void render(SealEffectPortal effect, MultiBufferSource buffers, PoseStack pose, int packedLighting, int packedOverlay, float partialTicks)
	{
		float spin = effect.getSeal().tickCount() + partialTicks;
		float radius = effect.getHoleSize(partialTicks) * 0.25F;
		if(radius <= 0.01F) return;
		
		view:
		{
			VertexConsumer output;
			float scale = 1.5F;
			float viewSpin = spin;
			
			if(effect.currentlyLinkedRemote == null)
			{
				output = buffers.getBuffer(RenderTypesTA.entityTranslucentBlur(PORTAL_OPAQUE));
			} else
			{
				currentWorld = effect.remoteViewArea;
				renderWorldToImage(effect.getSeal().getOrientedGlobalPos(), effect.currentlyLinkedRemote);
				scale = 0.75F;
				viewSpin = 100F * (portalPlaneRotation(effect.getSeal().getSealDirection()) + (float) Math.PI);
				output = buffers.getBuffer(RenderType.entitySolid(PORTAL_WORLD_VIEW_TEXTURE));
			}
			
			TESRArcaneSeal.renderSealPlaneMirrored(
					viewSpin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					radius * scale, 0xFFFFFFFF, -0.46F,
					16
			);
		}
		
		for(int i = 0; i < 5; i++)
		{
			int mul = (i % 2) * 2 - 1;
			VertexConsumer output = buffers.getBuffer(
					i == 3
					? RenderTypesTA.entityTranslucentAdditiveBlur(PORTAL_SEETHROUGH)
					: RenderType.entityTranslucent(PORTAL_SEETHROUGH)
			);
			TESRArcaneSeal.renderSealPlane(
					mul * spin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					radius * (1.5F + i / 5.0F * 0.25F), 0xFFFFFFFF, i * 0.001F - 0.43F
			);
		}
	}
	
	protected void renderWorldToImage(OrientedGlobalPos localSealPos, OrientedGlobalPos remoteSealPos)
	{
		var mc = Minecraft.getInstance();
		Camera camera = mc.gameRenderer.getMainCamera();
		TextureTarget target = portalViewTarget.get();
		
		target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
		
		if(!worldTextureRegistered)
		{
			mc.getTextureManager().register(PORTAL_WORLD_VIEW_TEXTURE, new AbstractTexture()
					{
						@Override
						public void load(ResourceManager manager)
						{
						}
						
						@Override
						public int getId()
						{
							return target.getColorTextureId();
						}
					}
			);
			worldTextureRegistered = true;
		}
		
		Vec3 sourceNormal = direction(localSealPos.dir());
		Vec3 destinationNormal = direction(remoteSealPos.dir()).scale(-1);
		Vec3 sourceUp = portalUp(sourceNormal);
		Vec3 destinationUp = portalUp(destinationNormal);
		Vec3 sourceRight = sourceUp.cross(sourceNormal).normalize();
		Vec3 destinationRight = destinationUp.cross(destinationNormal).normalize();
		
		Vec3 sourceCenter = center(localSealPos).add(sourceNormal.scale(0.5));
		Vec3 destinationCenter = center(remoteSealPos).add(direction(remoteSealPos.dir()).scale(0.5));
		Vec3 sourceCamera = camera.getPosition();
		Vec3 relativeCamera = sourceCamera.subtract(sourceCenter);
		Vec3 remoteCamera = destinationCenter
				.add(destinationRight.scale(relativeCamera.dot(sourceRight)))
				.add(destinationUp.scale(relativeCamera.dot(sourceUp)))
				// Keep the virtual camera on the outward side of the destination
				// seal. The view direction uses the portal's 180-degree crossing
				// rotation, but the camera position must not start inside the seal block.
				.add(destinationNormal.scale(relativeCamera.dot(sourceNormal)));
		
		// Use the same angle transform as teleportation, then construct the
		// camera-to-world quaternion with Minecraft's Camera.setRotation convention.
		float[] remoteAngles = SealEffectPortal.transformViewAngles(
				localSealPos.dir(), remoteSealPos.dir(), camera.getXRot(), camera.getYRot()
		);
		Quaternionf remoteRotation = new Quaternionf().rotationYXZ(
				(float) java.lang.Math.PI - remoteAngles[1] * ((float) java.lang.Math.PI / 180F),
				-remoteAngles[0] * ((float) java.lang.Math.PI / 180F),
				0F
		);
		
		Matrix4f oldProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
		Matrix4f projection = mc.gameRenderer.getProjectionMatrix(50F);
		
		var mainTarget = mc.getMainRenderTarget();
		var modelView = RenderSystem.getModelViewStack();
		boolean modelViewPushed = false;
		try
		{
			target.bindWrite(true);
			target.clear(Minecraft.ON_OSX);
			target.bindWrite(true);
			
			RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
			
			modelView.pushMatrix();
			modelViewPushed = true;
			modelView.identity();
			modelView.rotate(remoteRotation.conjugate());
			RenderSystem.applyModelViewMatrix();
			
			PoseStack pose = new PoseStack();
			pose.translate(-remoteCamera.x, -remoteCamera.y, -remoteCamera.z);
			MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
			renderer.collectRenderBuckets();
			renderer.render(buffers, pose);
			buffers.endLastBatch();
		} finally
		{
			if(modelViewPushed)
			{
				modelView.popMatrix();
				RenderSystem.applyModelViewMatrix();
			}
			
			RenderSystem.setProjectionMatrix(oldProjection, VertexSorting.DISTANCE_TO_ORIGIN);
			
			mainTarget.bindWrite(true);
		}
	}
	
	private static Vec3 direction(net.minecraft.core.Direction direction)
	{
		return new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
	}
	
	private static Vec3 center(OrientedGlobalPos pos)
	{
		return Vec3.atCenterOf(pos.pos());
	}
	
	private static Vec3 portalUp(Vec3 normal)
	{
		Vec3 up = new Vec3(0, 1, 0).subtract(normal.scale(normal.y));
		if(up.lengthSqr() < 1.0E-6) up = new Vec3(0, 0, 1);
		return up.normalize();
	}
	
	private static float portalPlaneRotation(net.minecraft.core.Direction direction)
	{
		return switch(direction)
		{
			case UP, NORTH -> Mth.PI;
			case EAST -> Mth.HALF_PI;
			case WEST -> -Mth.HALF_PI;
			case DOWN, SOUTH -> 0F;
		};
	}
}