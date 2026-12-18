package dev.zeith.thaumadds.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.zeith.thaumadds.content.tile.TileShadowEnchanter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESRShadowEnchanter
		implements IBESR<TileShadowEnchanter>
{
	@Override
	public void render(TileShadowEnchanter tile, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay)
	{
		ItemStack stack = tile.inventory.getItem(0);
		if(stack.isEmpty())
			stack = tile.inventory.getItem(1);
		if(stack.isEmpty())
			return;
		
		float ticks = tile.ticksExisted + partialTick;
		float bob = (float) Math.sin(Math.PI * (ticks / 60.0F % 60.0F)) * 0.05F;
		poseStack.pushPose();
		poseStack.translate(0.5, 1.0 + bob, 0.5);
		poseStack.mulPose(Axis.YP.rotationDegrees(ticks % 360.0F));
		poseStack.translate(0.08, 0.0, 0.0);
		if(stack.has(DataComponents.TOOL))
			poseStack.mulPose(Axis.ZP.rotationDegrees(45.0F));
		Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, light, overlay, poseStack, buffers, tile.getLevel(), tile.getBlockPos().hashCode());
		poseStack.popPose();
	}
}
