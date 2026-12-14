package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.item.ILeftClickItem;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class C2SPacketLeftClickState
		implements IPacket
{
	private static final String LC_KEY = InfoTA.MOD_ID + ":holding_left_click";
	protected boolean state;
	
	public C2SPacketLeftClickState(boolean state)
	{
		this.state = state;
	}
	
	public C2SPacketLeftClickState()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeBoolean(state);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		state = buf.readBoolean();
	}
	
	@Override
	public void serverExecute(PacketContext ctx)
	{
		var snd = ctx.getSender();
		setHoldingLeftClickState(snd, state);
		if(state)
		{
			var item = snd.getMainHandItem();
			if(item.getItem() instanceof ILeftClickItem it)
				it.onLeftClick(item, snd, state);
		}
	}
	
	public static void setHoldingLeftClickState(Player player, boolean state)
	{
		player.getPersistentData().putBoolean(LC_KEY, state);
	}
	
	public static boolean isHoldingLeftClick(Player player)
	{
		return player.getPersistentData().getBoolean(LC_KEY);
	}
}