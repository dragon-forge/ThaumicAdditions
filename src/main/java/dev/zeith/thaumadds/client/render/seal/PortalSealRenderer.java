package dev.zeith.thaumadds.client.render.seal;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.client.render.blockentity.EldritchPortalSurface;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.zeith.lzvm.molang.compiler.libs.MoLangEasing;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import dev.zeith.thaumadds.api.utils.OrientedGlobalPos;
import dev.zeith.thaumadds.client.ShadersTA;
import dev.zeith.thaumadds.client.render.RenderTypesTA;
import dev.zeith.thaumadds.client.render.tile.TESRArcaneSeal;
import dev.zeith.thaumadds.content.data.world.PortalSealData;
import dev.zeith.thaumadds.content.seal.instances.SealInstPortal;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.*;
import org.zeith.hammerlib.client.render.world.*;
import org.zeith.hammerlib.util.world.VirtualWorld;

import java.lang.Math;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Slf4j
@EventBusSubscriber(Dist.CLIENT)
public class PortalSealRenderer
		implements IClientSealRenderer<SealInstPortal>
{
	public static final ResourceLocation PORTAL_SEETHROUGH = InfoTA.tx("misc/portal_seethrough");
	public static final ResourceLocation PORTAL_COLORLESS = InfoTA.tx("misc/portal_colorless");
	public static final ResourceLocation PORTAL_WORLD_VIEW_TEXTURE = InfoTA.tx("dynamic/world_view");
	
	private static final float VIEW_FOG_START = 6.0F;
	private static final float VIEW_FOG_END = 14.0F;
	
	private static final List<VirtualWorldGeometry> GEOMETRIES = new LinkedList<>();
	
	protected VirtualWorld currentWorld;
	
	public static final Supplier<TextureTarget> PORTAL_VIEW_TARGET = Suppliers.memoize(() -> new TextureTarget(1024, 1024, true, Minecraft.ON_OSX));
	public static final Supplier<TextureTarget> PORTAL_POST_TARGET = Suppliers.memoize(() -> new TextureTarget(1024, 1024, false, Minecraft.ON_OSX));
	
	private static VertexBuffer fullScreenQuad;
	protected boolean worldTextureRegistered;
	
	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event)
	{
		if(Minecraft.getInstance().level == null)
		{
			GEOMETRIES.forEach(VirtualWorldGeometry::dispose);
			GEOMETRIES.clear();
			return;
		}
		
		var it = GEOMETRIES.iterator();
		while(it.hasNext())
		{
			var geom = it.next();
			if(geom.sinceLastUse().toSeconds() > 10)
			{
				if(!geom.isDisposed())
				{
					geom.dispose();
					if(PortalSealData.LOGGING)
						log.info("Disposed portal view that wasn't in use for over 10 seconds.");
				}
				it.remove();
			}
		}
	}
	
	@Override
	public void render(SealInstPortal effect, MultiBufferSource buffers, PoseStack pose, int packedLighting, int packedOverlay, float partialTicks)
	{
		ISealEntity seal = effect.getSeal();
		float spin = seal.tickCount() + partialTicks;
		float radius = effect.getHoleSize(partialTicks) * 0.25F;
		if(radius <= 0.01F) return;
		final int points = 16;
		
		view:
		{
			VertexConsumer output;
			float scale = 0.88F;
			float viewSpin = 0;
			
			output = buffers.getBuffer(EldritchPortalSurface.SURFACE);
			TESRArcaneSeal.renderSealPlaneMirrored(
					viewSpin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					radius * scale, 0xFFFFFFFF, -0.45F,
					points
			);
			
			if(effect.currentlyLinkedRemote != null)
			{
				currentWorld = effect.remoteViewArea;
				
				var sd = seal.getSealDirection().getOpposite();
				var distToCam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(
						Vec3.atLowerCornerWithOffset(
								seal.getSealPos(),
								0.5 + 0.5 * sd.getStepX(),
								0.5 + 0.5 * sd.getStepY(),
								0.5 + 0.5 * sd.getStepZ()
						)
				);
				int alpha = Math.clamp((int) ((1 - (distToCam - 1.5) * 0.125) * 255.0), 0, 255);
				
				if(alpha > 0)
				{
					renderWorldToImage(seal.getOrientedGlobalPos(), effect.currentlyLinkedRemote, radius * scale);
					
					viewSpin = 100.0F * (portalPlaneRotation(seal.getSealDirection()) + Mth.DEG_TO_RAD * 0);
					output = buffers.getBuffer(RenderTypesTA.entityTranslucentBlur(PORTAL_WORLD_VIEW_TEXTURE));
					TESRArcaneSeal.renderSealPlaneMirrored(
							viewSpin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
							radius * scale, FastColor.ARGB32.color(alpha, 0xFFFFFF), -0.445F,
							points
					);
				}
			}
		}
		
		var aspectTint = effect.getChannelAspect();
		for(int i = 0; i < 5; i += 4)
		{
			int mul = (i % 2) * 2 - 1;
			ResourceLocation portalTexture = PORTAL_SEETHROUGH;
			int color = 0xFFFFFFFF;
			boolean additive = i == 0;
			
			if(aspectTint != null && i > 1)
			{
				portalTexture = PORTAL_COLORLESS;
				color = FastColor.ARGB32.opaque(aspectTint.color());
			}
			
			VertexConsumer output = buffers.getBuffer(
					additive
					? RenderTypesTA.entityTranslucentAdditiveBlur(portalTexture)
					: RenderTypesTA.entityTranslucentBlur(portalTexture)
			);
			
			TESRArcaneSeal.renderSealPlane(
					mul * spin, pose, output, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
					radius * (1.5F + i / 5.0F * 0.5F), color, i * 0.001F - 0.43F
			);
		}
	}
	
	protected void renderWorldToImage(OrientedGlobalPos localSealPos, OrientedGlobalPos remoteSealPos, float radius)
	{
		CompletableFuture<VirtualWorldGeometry> g = currentWorld.renderState;
		if(g == null)
		{
			var remPos = remoteSealPos.pos();
			g = VirtualWorldRenderer.compileAsync(currentWorld, VertexSorting.byDistance(remPos.getX() + 0.5F, remPos.getY() + 0.5F, remPos.getZ() + 0.5F));
			g.thenAccept(GEOMETRIES::addLast);
		}
		
		Minecraft mc = Minecraft.getInstance();
		TextureTarget target = PORTAL_VIEW_TARGET.get();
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
							return PORTAL_POST_TARGET.get().getColorTextureId();
						}
					}
			);
			worldTextureRegistered = true;
		}
		
		
		VirtualWorldGeometry geom;
		if(g.isDone()) geom = g.join();
		else geom = null;
		if(geom == null || geom.isDisposed()) return;
		
		Camera camera = mc.gameRenderer.getMainCamera();
		
		Matrix4f M_src = portalMatrix(localSealPos);
		Matrix4f M_dest = portalMatrix(remoteSealPos);
		
		Matrix4f flip = new Matrix4f().rotationZ((float) Math.PI);
		
		Matrix4f portalTransform = new Matrix4f(M_dest)
				.mul(flip)
				.mul(new Matrix4f(M_src).invert());
		
		Matrix4f cameraWorld = new Matrix4f()
				.translationRotate(
						camera.getPosition().toVector3f(),
						camera.rotation()
				);
		
		Matrix4f remoteCameraWorld = new Matrix4f(portalTransform)
				.mul(cameraWorld);
		
		Vector3f remoteCameraPosition =
				remoteCameraWorld.getTranslation(new Vector3f());
		
		float near = 0.01F;
		float far = 256.0F;
		
		Matrix4f mvMatrix = createPortalView(
				M_dest,
				remoteCameraPosition
		);
		
		Matrix4f projection = createPortalProjection(
				M_dest,
				mvMatrix,
				radius * 2.0F,
				radius * 2.0F,
				near,
				far
		);
		
		if(projection == null)
			return;
		
		var mainTarget = mc.getMainRenderTarget();
		try
		{
			target.clear(Minecraft.ON_OSX);
			target.bindWrite(true);
			
			float[] fog = RenderSystem.getShaderFogColor();
			float pRed = fog[0];
			float pGreen = fog[1];
			float pBlue = fog[2];
			float pAlpha = fog[3];
			float oldFogStart = RenderSystem.getShaderFogStart();
			float oldFogEnd = RenderSystem.getShaderFogEnd();
			
			Matrix4f mvRotationOnly = new Matrix4f(mvMatrix).setTranslation(0.0F, 0.0F, 0.0F);
			
			long msSincePopulation = geom.sincePopulated().toMillis();
			float maxVis = (1.0F + Mth.sin(msSincePopulation % 3600L / 10.0F * Mth.DEG_TO_RAD)) / 2.0F;
			float appear = (float) MoLangEasing.easeOutBack(0, 1, Math.min(msSincePopulation, 500L) / 500.0);
			float fogStart = VIEW_FOG_START * appear * (0.6F + maxVis * 0.4F);
			float fogEnd = VIEW_FOG_END * appear;
			
			RenderSystem.setShaderFogStart(fogStart);
			RenderSystem.setShaderFogEnd(fogEnd);
			RenderSystem.setShaderFogColor(0.0F, 0.0F, 0.0F, 1.0F);
			
			geom.render(mvRotationOnly, projection, new IVirtualStateHandler()
					{
						@Override
						public void setup(RenderType type, ShaderInstance instance)
						{
							var offset = instance.CHUNK_OFFSET;
							if(offset != null) offset.set(-remoteCameraPosition.x, -remoteCameraPosition.y, -remoteCameraPosition.z);
						}
						
						@Override
						public void teardown(RenderType type, ShaderInstance instance)
						{
							var offset = instance.CHUNK_OFFSET;
							if(offset != null) offset.set(0.0F, 0.0F, 0.0F);
						}
					}
			);
			
			RenderSystem.setShaderFogColor(pRed, pGreen, pBlue, pAlpha);
			RenderSystem.setShaderFogStart(oldFogStart);
			RenderSystem.setShaderFogEnd(oldFogEnd);
			
			postProcessPortalView(target, near, far, fogStart, fogEnd);
		} catch(Exception e)
		{
			log.error("Failed to render camera:", e);
		} finally
		{
			mainTarget.bindWrite(true);
		}
	}
	
	private static void ensureFullScreenQuad()
	{
		if(fullScreenQuad != null) return;
		
		var bb = new BufferBuilder(
				new ByteBufferBuilder(256), VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_TEX);
		bb.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
		bb.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
		bb.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
		bb.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
		bb.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
		bb.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
		
		var mesh = bb.build();
		if(mesh == null) return;
		
		var vb = new VertexBuffer(VertexBuffer.Usage.STATIC);
		vb.bind();
		vb.upload(mesh);
		VertexBuffer.unbind();
		fullScreenQuad = vb;
	}
	
	protected void postProcessPortalView(TextureTarget scene, float near, float far, float fogStart, float fogEnd)
	{
		var sdr = ShadersTA.getPortalFX();
		if(sdr == null) return;
		
		ensureFullScreenQuad();
		if(fullScreenQuad == null) return;
		
		TextureTarget post = PORTAL_POST_TARGET.get();
		post.bindWrite(true);
		
		RenderSystem.disableDepthTest();
		
		sdr.setDefaultUniforms(VertexFormat.Mode.TRIANGLES, new Matrix4f(), new Matrix4f(), Minecraft.getInstance().getWindow());
		sdr.setSampler("SceneColor", scene.getColorTextureId());
		sdr.setSampler("DepthTex", scene.getDepthTextureId());
		
		var uNear = sdr.getUniform("PortalNear");
		if(uNear != null) uNear.set(near);
		var uFar = sdr.getUniform("PortalFar");
		if(uFar != null) uFar.set(far);
		var fadeStart = sdr.getUniform("PortalFadeStart");
		if(fadeStart != null) fadeStart.set(fogStart);
		var fadeEnd = sdr.getUniform("PortalFadeEnd");
		if(fadeEnd != null) fadeEnd.set(fogEnd);
		
		sdr.apply();
		
		fullScreenQuad.bind();
		fullScreenQuad.draw();
		VertexBuffer.unbind();
		
		sdr.clear();
		
		RenderSystem.enableDepthTest();
	}
	
	public static Matrix4f createPortalView(Matrix4f destinationPortal, Vector3f cameraPosition)
	{
		Vector3f forward = destinationPortal.transformDirection(new Vector3f(0, 1, 0)).normalize();
		Vector3f up = destinationPortal.transformDirection(new Vector3f(0, 0, 1)).normalize();
		return new Matrix4f().lookAt(
				cameraPosition,
				new Vector3f(cameraPosition).add(forward),
				up
		);
	}
	
	public static Matrix4f createPortalProjection(Matrix4f destinationPortal, Matrix4f portalView, float portalWidth, float portalHeight, float near, float far)
	{
		float halfW = portalWidth * 0.5F;
		float halfH = portalHeight * 0.5F;
		
		float left = Float.POSITIVE_INFINITY;
		float right = Float.NEGATIVE_INFINITY;
		float bottom = Float.POSITIVE_INFINITY;
		float top = Float.NEGATIVE_INFINITY;
		
		for(int x = -1; x <= 1; x += 2)
		{
			for(int z = -1; z <= 1; z += 2)
			{
				Vector3f corner = new Vector3f(
						x * halfW,
						0,
						z * halfH
				);
				
				destinationPortal.transformPosition(corner);
				portalView.transformPosition(corner);
				
				if(corner.z >= -near)
					return null;
				
				float px = -near * corner.x / corner.z;
				float py = -near * corner.y / corner.z;
				
				left = Math.min(left, px);
				right = Math.max(right, px);
				bottom = Math.min(bottom, py);
				top = Math.max(top, py);
			}
		}
		
		if(right - left < 1.0E-6F || top - bottom < 1.0E-6F)
			return null;
		
		return new Matrix4f().frustum(
				left, right,
				bottom, top,
				near, far
		);
	}
	
	private static Matrix4f portalMatrix(OrientedGlobalPos pos)
	{
		BlockPos p = pos.pos();
		Direction dir = pos.dir();
		
		return new Matrix4f()
				.translate(
						p.getX() + 0.5F - dir.getStepX() * 0.5F,
						p.getY() + 0.5F - dir.getStepY() * 0.5F,
						p.getZ() + 0.5F - dir.getStepZ() * 0.5F
				)
				.rotate(dir.getRotation());
	}
	
	private static float portalPlaneRotation(Direction direction)
	{
		return switch(direction)
		{
			case UP, NORTH -> Mth.PI;
			case EAST -> Mth.HALF_PI;
			case WEST -> -Mth.HALF_PI;
			case DOWN, SOUTH -> 0.0F;
		};
	}
}