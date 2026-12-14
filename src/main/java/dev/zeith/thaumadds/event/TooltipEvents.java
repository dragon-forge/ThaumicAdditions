package dev.zeith.thaumadds.event;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.init.DataComponentsTA;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber
public class TooltipEvents
{
	@SubscribeEvent
	public static void onItemTooltip_phantom(AddAttributeTooltipsEvent e)
	{
		var it = e.getStack();
		if(it.getOrDefault(DataComponentsTA.PHANTOM, false))
			e.addTooltipLines(Component.translatable("tooltip." + InfoTA.MOD_ID + ".phantom").withStyle(ChatFormatting.BLUE));
		if(it.getOrDefault(DataComponentsTA.DISABLE_ARMOR_EFFECT, false))
			e.addTooltipLines(Component.translatable("tooltip." + InfoTA.MOD_ID + ".armor_effects_disabled").withColor(0xE26838));
	}
	
	@SubscribeEvent
	public static void onItemTooltip_visSalt(ItemTooltipEvent e)
	{
		var it = e.getItemStack();
		var salt = it.get(DataComponentsTA.VIS_SALT);
		if(salt == null || salt.isEmpty()) return;
		int maxSalt = it.getOrDefault(DataComponentsTA.VIS_SALT_CAPACITY, ItemVisSalt.MAX_VIS);
		
		var out = e.getToolTip();
		out.add(Component
				.translatable("tooltip." + InfoTA.MOD_ID + ".vis_salt",
						Component.literal(Integer.toString(salt.totalAmount())), Component.literal(Integer.toString(maxSalt))
				).withColor(InfoTA.AURA_COLOR)
		);
		var aspects = salt.contents().sortedByAmount().reversed();
		
		for(int i = 0, len = aspects.size(); i < len; i++)
		{
			var entry = aspects.get(i);
			var aspect = entry.aspect();
			
			var named = AspectKnowledgeAccess.isKnown(aspect)
			            ? Component.translatable(
					"tooltip.thaumaturge.amount", AspectComponents.name(aspect), entry.amount())
			            : AspectComponents.name(aspect);
			
			out.add(Component.literal("  ").append(named).withColor(entry.aspect().value().color()));
			if(i >= 3) // Render 4
			{
				int more = len - i - 1;
				if(more > 0) out.add(Component.literal("  + " + more + "...").withStyle(ChatFormatting.GRAY));
				return;
			}
		}
	}
}
