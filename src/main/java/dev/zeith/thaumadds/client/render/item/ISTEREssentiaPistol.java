package dev.zeith.thaumadds.client.render.item;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.essentia.IEssentiaJar;
import com.leclowndu93150.thaumaturge.client.render.blockentity.JarRenderer;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import dev.zeith.thaumadds.content.item.ItemEssentiaPistol;
import net.minecraft.client.renderer.*;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.*;

public class ISTEREssentiaPistol
		extends ZeithTechISTER
{
	@Override
	public void renderByItem(ItemStack pStack, ItemDisplayContext pDisplayContext, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay)
	{
		// Renders the base model
		renderAllOverrides(pStack, pDisplayContext, pPoseStack, pBuffer, pPackedLight, pPackedOverlay);
		
		var jar = ItemEssentiaPistol.getJar(pStack);
		if(!(jar.getItem() instanceof BlockItem jarBlockItem)) return;
		AspectInstance aspect = extractContents(jar);
		if(aspect == null) return;
		
		int color = FastColor.ARGB32.opaque(aspect.aspect().value().color());
		int capacity = jarBlockItem.getBlock() instanceof IEssentiaJar jarIt ? jarIt.jarCapacity() : IEssentiaJar.DEFAULT_CAPACITY;
		float fill = Math.min(aspect.amount() / (float) capacity, 1.0F);
		
		var sprite = JarRenderer.ANIMATED_GLOW_MATERIAL.sprite();
		VertexConsumer buffer = sprite.wrap(pBuffer.getBuffer(Sheets.cutoutBlockSheet()));
		
		pPoseStack.pushPose();
		pPoseStack.mulPose(Axis.XP.rotationDegrees(22.5F));
		pPoseStack.translate(0.0F, 0.55F, 0.0F);
		
		PoseStack.Pose pose = pPoseStack.last();
		
		float x0 = 0.475F;
		float y0 = 0.0F;
		float z0 = 0.495F;
		
		float x1 = 0.56F;
		float y1 = 0.18F * fill;
		float z1 = 0.56F;
		
		// X+
		JarRenderer.addVertex(buffer, pose, x1, y0, z0, z0, y0, color, pPackedLight, 1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z0, z0, y1, color, pPackedLight, 1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z1, z1, y1, color, pPackedLight, 1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y0, z1, z1, y0, color, pPackedLight, 1.0F, 0.0F, 0.0F);
		
		// X-
		JarRenderer.addVertex(buffer, pose, x0, y0, z1, z1, y0, color, pPackedLight, -1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y1, z1, z1, y1, color, pPackedLight, -1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y1, z0, z0, y1, color, pPackedLight, -1.0F, 0.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y0, z0, z0, y0, color, pPackedLight, -1.0F, 0.0F, 0.0F);
		
		// Y+
		JarRenderer.addVertex(buffer, pose, x0, y1, z0, x0, z0, color, pPackedLight, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y1, z1, x0, z1, color, pPackedLight, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z1, x1, z1, color, pPackedLight, 0.0F, 1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z0, x1, z0, color, pPackedLight, 0.0F, 1.0F, 0.0F);
		
		// Y-
		JarRenderer.addVertex(buffer, pose, x1, y0, z0, x1, z0, color, pPackedLight, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x1, y0, z1, x1, z1, color, pPackedLight, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y0, z1, x0, z1, color, pPackedLight, 0.0F, -1.0F, 0.0F);
		JarRenderer.addVertex(buffer, pose, x0, y0, z0, x0, z0, color, pPackedLight, 0.0F, -1.0F, 0.0F);
		
		// Z+
		JarRenderer.addVertex(buffer, pose, x0, y0, z0, x0, y0, color, pPackedLight, 0.0F, 0.0F, -1.0F);
		JarRenderer.addVertex(buffer, pose, x0, y1, z0, x0, y1, color, pPackedLight, 0.0F, 0.0F, -1.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z0, x1, y1, color, pPackedLight, 0.0F, 0.0F, -1.0F);
		JarRenderer.addVertex(buffer, pose, x1, y0, z0, x1, y0, color, pPackedLight, 0.0F, 0.0F, -1.0F);
		
		// Z-
		JarRenderer.addVertex(buffer, pose, x1, y0, z1, x1, y0, color, pPackedLight, 0.0F, 0.0F, 1.0F);
		JarRenderer.addVertex(buffer, pose, x1, y1, z1, x1, y1, color, pPackedLight, 0.0F, 0.0F, 1.0F);
		JarRenderer.addVertex(buffer, pose, x0, y1, z1, x0, y1, color, pPackedLight, 0.0F, 0.0F, 1.0F);
		JarRenderer.addVertex(buffer, pose, x0, y0, z1, x0, y0, color, pPackedLight, 0.0F, 0.0F, 1.0F);
		
		pPoseStack.popPose();
	}
	
	private static AspectInstance extractContents(ItemStack stack)
	{
		var lst = stack.get(TTDataComponents.ESSENTIA_CONTENTS.get());
		if(lst == null || lst.isEmpty()) return null;
		return lst.contents().entries().getFirst();
	}
}