package dev.zeith.thaumadds.util;

import com.leclowndu93150.thaumaturge.api.capability.ResearchFlag;
import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.leclowndu93150.thaumaturge.api.warp.*;
import com.leclowndu93150.thaumaturge.registry.*;
import com.mojang.authlib.GameProfile;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.util.java.ULID;

public class ThaumicHelper
{
	public static final GameProfile AUTOMATIONS = new GameProfile(ULID.parse("01MA5KR9FHFMPVCKAF5JRM9CBH"), InfoTA.id("automations").toLanguageKey());
	
	public static InteractionResult useItem(ServerLevel level, ItemStack stack, BlockPos clickCoord, Vec3 clickPos, Direction clickFace)
	{
		if(stack.isEmpty())
			return InteractionResult.FAIL;
		return useItem(level, stack, new BlockHitResult(clickPos, clickFace, clickCoord, false));
	}
	
	public static InteractionResult useItem(ServerLevel level, ItemStack stack, BlockHitResult hit)
	{
		if(stack.isEmpty())
			return InteractionResult.FAIL;
		var player = FakePlayerFactory.get(level, AUTOMATIONS);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		var res = stack.getItem().useOn(new UseOnContext(
				level,
				player,
				InteractionHand.MAIN_HAND,
				stack,
				hit
		));
		return res;
	}
	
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