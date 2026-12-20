package dev.zeith.thaumadds.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.zeith.thaumadds.InfoTA;
import lombok.Getter;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

@EventBusSubscriber(Dist.CLIENT)
public class ShadersTA
{
	@Getter
	private static ShaderInstance portalFX;
	
	@Getter
	private static ShaderInstance entityTranslucentEmissiveNoDiscard;
	
	@SubscribeEvent
	public static void registerShaders(RegisterShadersEvent e)
			throws IOException
	{
		e.registerShader(
				new ShaderInstance(e.getResourceProvider(), InfoTA.id("post/portal_fx"), DefaultVertexFormat.POSITION_TEX),
				sdr -> portalFX = sdr
		);
		e.registerShader(
				new ShaderInstance(e.getResourceProvider(), InfoTA.id("rendertype/entity_translucent_emissive_nodiscard"), DefaultVertexFormat.NEW_ENTITY),
				sdr -> entityTranslucentEmissiveNoDiscard = sdr
		);
	}
}