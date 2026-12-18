package dev.zeith.thaumadds.net;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.client.screen.GuiSealGlobe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.*;
import net.neoforged.api.distmarker.*;
import org.zeith.hammerlib.net.*;

import java.util.*;

@MainThreaded
public class S2CUpdateSealGlobe
		implements IPacket
{
	protected List<Holder<IAspect>> aspects;
	protected int max;
	protected Component description;
	
	public S2CUpdateSealGlobe(List<Holder<IAspect>> aspects, int max, Component description)
	{
		this.aspects = aspects;
		this.max = max;
		this.description = description;
	}
	
	public S2CUpdateSealGlobe()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeVarInt(max);
		ComponentSerialization.STREAM_CODEC.encode(buf, description);
		buf.writeVarInt(aspects.size());
		for(Holder<IAspect> a : aspects)
		{
			var valid = a != null && a.isBound() && a.getKey() != null;
			buf.writeBoolean(valid);
			if(valid) buf.writeResourceKey(a.getKey());
		}
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		max = buf.readVarInt();
		description = ComponentSerialization.STREAM_CODEC.decode(buf);
		int count = buf.readVarInt();
		aspects = new ArrayList<>(count);
		for(int i = 0; i < count; i++)
			if(buf.readBoolean())
				aspects.add(buf.registryAccess().holder(buf.readResourceKey(IAspect.REGISTRY_KEY)).orElse(null));
			else
				aspects.add(null);
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientExecute(PacketContext ctx)
	{
		GuiSealGlobe gui;
		if(Minecraft.getInstance().screen instanceof GuiSealGlobe globe) gui = globe;
		else Minecraft.getInstance().setScreen(gui = new GuiSealGlobe());
		gui.setup(aspects, max, description);
	}
}