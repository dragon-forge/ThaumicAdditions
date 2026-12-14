package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.api.research.ResearchEvent;
import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;

@EventBusSubscriber
public final class ResearchTA
{
	private static final Map<ResourceLocation, ResourceLocation> AUTOCOMPLETE_ALIASES = new HashMap<>();
	
	static
	{
		bindAutocomplete(Resources.location("thaumaturge", "base_eldritch"), InfoTA.id("base_eldritch"));
	}
	
	private ResearchTA()
	{
	}
	
	public static void bindAutocomplete(ResourceLocation base, ResourceLocation autocompleted)
	{
		AUTOCOMPLETE_ALIASES.put(base, autocompleted);
	}
	
	@SubscribeEvent
	public static void onResearchCompleted(ResearchEvent.Completed event)
	{
		ResourceLocation alias = AUTOCOMPLETE_ALIASES.get(event.research());
		if(alias == null) return;
		if(event.player() instanceof ServerPlayer player) ResearchManager.complete(player, alias);
	}
	
	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event)
	{
		if(event.getEntity() instanceof ServerPlayer player)
		{
			var access = PlayerResearchAccess.of(player);
			AUTOCOMPLETE_ALIASES.forEach((check, complete) ->
			{
				if(access.hasCompleted(check) && !access.hasCompleted(complete))
					ResearchManager.complete(player, complete);
			});
		}
	}
}