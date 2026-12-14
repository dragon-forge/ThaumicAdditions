package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.content.container.ContainerShadowEnchanter;
import dev.zeith.thaumadds.content.tile.TileShadowEnchanter;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.enchantment.Enchantment;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class C2SPacketSetShadowLevel
		implements IPacket
{
	Holder<Enchantment> ench;
	int action;
	
	public C2SPacketSetShadowLevel(Holder<Enchantment> ench, int action)
	{
		this.ench = ench;
		this.action = action;
	}
	
	public C2SPacketSetShadowLevel()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeResourceKey(ench.getKey());
		buf.writeVarInt(action);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		ench = buf.registryAccess().holderOrThrow(buf.readResourceKey(Registries.ENCHANTMENT));
		action = buf.readVarInt();
	}
	
	@Override
	public void serverExecute(PacketContext ctx)
	{
		var mp = ctx.getSender();
		if(mp != null && mp.containerMenu instanceof ContainerShadowEnchanter cse)
		{
			TileShadowEnchanter tile = cse.getTile();
			if(tile != null && this.ench != null)
			{
				if(action == 1)
					tile.setLevel(this.ench, 1, mp);
				else if(action == 2)
					tile.setLevel(this.ench, -1, mp);
			}
		}
	}
}