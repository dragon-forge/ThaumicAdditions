package dev.zeith.thaumadds.api.seal.effect.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.api.distmarker.*;

public interface IClientSealRenderer<E extends SealEffectInstance<?>>
{
	@OnlyIn(Dist.CLIENT)
	void render(E effect, MultiBufferSource buffers, PoseStack pose, int packedLighting, int packedOverlay, float partialTicks);
}