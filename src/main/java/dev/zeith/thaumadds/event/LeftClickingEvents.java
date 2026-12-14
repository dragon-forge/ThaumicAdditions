package dev.zeith.thaumadds.event;

import dev.zeith.thaumadds.net.C2SPacketLeftClickState;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.zeith.hammerlib.net.Network;

@EventBusSubscriber(Dist.CLIENT)
public class LeftClickingEvents
{
	private static boolean keyBindAttack;
	
	@SubscribeEvent
	public static void clientTick(RenderFrameEvent.Pre e)
	{
		var player = Minecraft.getInstance().player;
		if(player == null)
		{
			keyBindAttack = false;
			return;
		}
		
		var mapping = Minecraft.getInstance().options.keyAttack;
		if(mapping.isDown() != keyBindAttack)
		{
			keyBindAttack = !keyBindAttack;
			Network.sendToServer(new C2SPacketLeftClickState(keyBindAttack));
			C2SPacketLeftClickState.setHoldingLeftClickState(player, keyBindAttack);
		}
	}
}