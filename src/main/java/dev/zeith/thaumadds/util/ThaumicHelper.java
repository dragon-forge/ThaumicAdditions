package dev.zeith.thaumadds.util;

import com.leclowndu93150.thaumaturge.api.capability.ResearchFlag;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.warp.*;
import com.leclowndu93150.thaumaturge.registry.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class ThaumicHelper
{
	public static boolean applyWarpWard(Player player, boolean visible)
	{
		if(player.level().isClientSide() || player.hasEffect(TTMobEffects.WARP_WARD))
			return false;
		
		int warp = WarpHelper.getWarp(player).get(WarpType.PERMANENT);
		int div = Math.max(1, (int) Math.sqrt(warp));
		
		player.addEffect(new MobEffectInstance(TTMobEffects.WARP_WARD, Math.min(32000, 200000 / div), 0, true, visible));
		
		return true;
	}
	
	public static void unlockAddendum(ServerPlayer player, @Nullable ResourceLocation researchId, ResourceLocation addendumResearchId, boolean notifyPlayer)
	{
		var knowledge = player.getData(TTAttachments.KNOWLEDGE);
		
		if(addendumResearchId == null || knowledge.hasCompleted(addendumResearchId)) return;
		boolean learned = knowledge.learn(addendumResearchId);
		boolean completed = knowledge.markComplete(addendumResearchId);
		if(learned || completed)
			knowledge.queueSync(player);
		
		var research = researchId == null ? null : player.registryAccess().holder(ResourceKey.create(IResearchEntry.REGISTRY_KEY, researchId)).orElse(null);
		if(research != null)
		{
			if(notifyPlayer) player.sendSystemMessage(Component
					.translatable("message.thaumaturge.research.addendum_added", Component.translatable(research.value().nameKey()))
					.withStyle(ChatFormatting.DARK_PURPLE)
			);
			knowledge.addFlag(researchId, ResearchFlag.PAGE);
		}
	}
}