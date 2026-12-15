package dev.zeith.thaumadds.api.seal.effect.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import net.minecraft.client.renderer.MultiBufferSource;

public record SealRenderer<I extends SealEffectInstance<?>>(I instance, IClientSealRenderer<I> renderer)
{
	public void render(MultiBufferSource buffers, PoseStack pose, int packedLighting, int packedOverlay, float partialTicks)
	{
		if(renderer != null)
			renderer.render(instance, buffers, pose, packedLighting, packedOverlay, partialTicks);
	}
}