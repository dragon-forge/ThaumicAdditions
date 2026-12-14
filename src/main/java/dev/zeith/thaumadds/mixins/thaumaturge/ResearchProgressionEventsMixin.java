package dev.zeith.thaumadds.mixins.thaumaturge;

import com.leclowndu93150.thaumaturge.content.research.*;
import com.llamalad7.mixinextras.sugar.Local;
import dev.zeith.thaumadds.init.DataMapsTA;
import dev.zeith.thaumadds.util.ThaumicHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResearchProgressionEvents.class)
public class ResearchProgressionEventsMixin
{
	@Inject(
			method = "recordCrafted",
			at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/research/PlayerKnowledge;knows(Lnet/minecraft/resources/ResourceLocation;)Z")
	)
	private static void TA_recordResearch(ServerPlayer player, ItemStack crafted, CallbackInfo ci, @Local PlayerKnowledge knowledge)
	{
		var entry = crafted.getItemHolder().getData(DataMapsTA.ADDENDUM_UNLOCKING);
		if(entry == null) return;
		ThaumicHelper.unlockAddendum(player,
				entry.target().unwrapKey().map(ResourceKey::location).orElse(null),
				entry.providedResearch(),
				!entry.silent()
		);
	}
}
