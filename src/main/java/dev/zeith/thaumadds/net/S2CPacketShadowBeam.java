package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.client.render.ShadowBeamRenderer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import org.zeith.hammerlib.net.*;

import java.util.*;

@MainThreaded
public class S2CPacketShadowBeam
		implements IPacket
{
	private List<Vec3> points = List.of();
	private int color, lifespan;
	
	public S2CPacketShadowBeam()
	{
	}
	
	public S2CPacketShadowBeam(List<Vec3> points, int color, int lifespan)
	{
		this.points = List.copyOf(points);
		this.color = color;
		this.lifespan = lifespan;
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeVarInt(lifespan);
		buf.writeInt(color);
		buf.writeVarInt(points.size());
		for(Vec3 point : points) buf.writeVec3(point);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		lifespan = buf.readVarInt();
		color = buf.readInt();
		int size = Math.min(64, buf.readVarInt());
		List<Vec3> read = new ArrayList<>(size);
		for(int i = 0; i < size; i++) read.add(buf.readVec3());
		points = read;
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		var level = ctx.getLevel();
		if(level != null && points.size() > 1)
			ShadowBeamRenderer.add(level, points, color, lifespan);
	}
}