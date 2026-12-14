package dev.zeith.thaumadds.mixins.client;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.DataComponentsTA;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlyerRendererMixin
{
	@Inject(
			method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("HEAD")
	)
	private void TA_renderPre(
			AbstractClientPlayer pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CallbackInfo ci,
			@Share(namespace = InfoTA.MOD_ID, value = "hasPhantom") LocalBooleanRef hasPhantom,
			@Share(namespace = InfoTA.MOD_ID, value = "phantom") LocalRef<ItemStack[]> phantom
	)
	{
		var inv = pEntity.getInventory().armor;
		boolean hasPhantomB = false;
		ItemStack[] armor = new ItemStack[inv.size()];
		for(int i = 0; i < armor.length; i++)
		{
			var it = inv.get(i);
			if(!it.getOrDefault(DataComponentsTA.PHANTOM, false)) continue;
			armor[i] = it;
			inv.set(i, ItemStack.EMPTY);
			hasPhantomB = true;
		}
		
		hasPhantom.set(hasPhantomB);
		if(hasPhantomB)
			phantom.set(armor);
	}
	
	@Inject(
			method = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
			at = @At("TAIL")
	)
	private void TA_renderPost(
			AbstractClientPlayer pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight, CallbackInfo ci,
			@Share(namespace = InfoTA.MOD_ID, value = "hasPhantom") LocalBooleanRef hasPhantom,
			@Share(namespace = InfoTA.MOD_ID, value = "phantom") LocalRef<ItemStack[]> phantom
	)
	{
		if(!hasPhantom.get()) return;
		var inv = pEntity.getInventory().armor;
		ItemStack[] armor = phantom.get();
		for(int i = 0; i < armor.length; i++)
		{
			var it = armor[i];
			if(it != null) inv.set(i, it);
		}
	}
}