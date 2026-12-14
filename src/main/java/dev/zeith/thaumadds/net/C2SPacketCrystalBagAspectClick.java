package dev.zeith.thaumadds.net;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.content.container.ContainerCrystalBag;
import lombok.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import org.zeith.hammerlib.net.*;

@MainThreaded
@NoArgsConstructor
@AllArgsConstructor
public class C2SPacketCrystalBagAspectClick
		implements IPacket
{
	protected ResourceKey<IAspect> aspect;
	protected boolean shift;
	protected int btn;
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeBoolean(aspect != null);
		if(aspect != null) buf.writeResourceKey(aspect);
		buf.writeBoolean(shift);
		buf.writeShort(btn);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		if(buf.readBoolean()) aspect = buf.readResourceKey(IAspect.REGISTRY_KEY);
		else aspect = null;
		shift = buf.readBoolean();
		btn = buf.readShort();
	}
	
	@Override
	public void serverExecute(PacketContext ctx)
	{
		var mp = ctx.getSender();
		if(mp != null && mp.containerMenu instanceof ContainerCrystalBag bag)
		{
			bag.onAspectClick(mp, aspect, shift, btn);
		}
	}
}