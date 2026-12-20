package dev.zeith.thaumadds.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import dev.zeith.thaumadds.client.ShadersTA;
import net.minecraft.Util;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;

import java.util.function.BiFunction;

public final class RenderTypesTA
{
	public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER_NODISCARD = new RenderStateShard.ShaderStateShard(ShadersTA::getEntityTranslucentEmissiveNoDiscard);
	
	public static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY = new RenderStateShard.TransparencyStateShard(
			"thaumadds_additive_translucent_transparency",
			() ->
			{
				RenderSystem.enableBlend();
				RenderSystem.blendFuncSeparate(
						GlStateManager.SourceFactor.SRC_ALPHA,
						GlStateManager.DestFactor.ONE,
						GlStateManager.SourceFactor.ONE,
						GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
				);
			},
			() ->
			{
				RenderSystem.disableBlend();
				RenderSystem.defaultBlendFunc();
			}
	);
	
	private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT_ADDITIVE = Util.memoize((texture, outline) ->
	{
		RenderType.CompositeState state = RenderType.CompositeState
				.builder()
				.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER_NODISCARD)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
				.setTransparencyState(ADDITIVE_TRANSPARENCY)
				.setCullState(RenderStateShard.NO_CULL)
				.setWriteMaskState(RenderStateShard.COLOR_WRITE)
				.setOverlayState(RenderStateShard.OVERLAY)
				.createCompositeState(outline);
		return RenderType.create("thaumadds_entity_translucent_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, state);
	});
	
	private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT_ADDITIVE_BLUR = Util.memoize((texture, outline) ->
	{
		RenderType.CompositeState state = RenderType.CompositeState
				.builder()
				.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER_NODISCARD)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, true, false))
				.setTransparencyState(ADDITIVE_TRANSPARENCY)
				.setCullState(RenderStateShard.NO_CULL)
				.setWriteMaskState(RenderStateShard.COLOR_WRITE)
				.setOverlayState(RenderStateShard.OVERLAY)
				.createCompositeState(outline);
		return RenderType.create("thaumadds_entity_translucent_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, state);
	});
	
	private static final BiFunction<ResourceLocation, Boolean, RenderType> ENTITY_TRANSLUCENT_BLUR = Util.memoize((texture, outline) ->
	{
		RenderType.CompositeState state = RenderType.CompositeState
				.builder()
				.setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER_NODISCARD)
				.setTextureState(new RenderStateShard.TextureStateShard(texture, true, false))
				.setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY)
				.setCullState(RenderStateShard.NO_CULL)
				.setWriteMaskState(RenderStateShard.COLOR_WRITE)
				.setOverlayState(RenderStateShard.OVERLAY)
				.createCompositeState(outline);
		return RenderType.create("thaumadds_entity_translucent_additive", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, 1536, true, true, state);
	});
	
	private RenderTypesTA() {}
	
	public static RenderType entityTranslucentAdditiveBlur(ResourceLocation pLocation, boolean pOutline)
	{
		return ENTITY_TRANSLUCENT_ADDITIVE_BLUR.apply(pLocation, pOutline);
	}
	
	public static RenderType entityTranslucentAdditiveBlur(ResourceLocation pLocation)
	{
		return entityTranslucentAdditiveBlur(pLocation, true);
	}
	
	public static RenderType entityTranslucentBlur(ResourceLocation pLocation, boolean pOutline)
	{
		return ENTITY_TRANSLUCENT_BLUR.apply(pLocation, pOutline);
	}
	
	public static RenderType entityTranslucentBlur(ResourceLocation pLocation)
	{
		return entityTranslucentBlur(pLocation, true);
	}
	
	public static RenderType entityTranslucentAdditive(ResourceLocation pLocation, boolean pOutline)
	{
		return ENTITY_TRANSLUCENT_ADDITIVE.apply(pLocation, pOutline);
	}
	
	public static RenderType entityTranslucentAdditive(ResourceLocation pLocation)
	{
		return entityTranslucentAdditive(pLocation, true);
	}
}