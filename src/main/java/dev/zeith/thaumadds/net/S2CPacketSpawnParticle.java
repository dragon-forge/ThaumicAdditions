package dev.zeith.thaumadds.net;

import net.minecraft.core.particles.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class S2CPacketSpawnParticle
		implements IPacket
{
	protected ParticleOptions options;
	protected double x, y, z;
	protected double motionX, motionY, motionZ;
	
	public S2CPacketSpawnParticle(ParticleOptions options, double x, double y, double z, double motionX, double motionY, double motionZ)
	{
		this.options = options;
		this.x = x;
		this.y = y;
		this.z = z;
		this.motionX = motionX;
		this.motionY = motionY;
		this.motionZ = motionZ;
	}
	
	public S2CPacketSpawnParticle()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		ParticleTypes.STREAM_CODEC.encode(buf, options);
		buf.writeDouble(x);
		buf.writeDouble(y);
		buf.writeDouble(z);
		buf.writeDouble(motionX);
		buf.writeDouble(motionY);
		buf.writeDouble(motionZ);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		options = ParticleTypes.STREAM_CODEC.decode(buf);
		x = buf.readDouble();
		y = buf.readDouble();
		z = buf.readDouble();
		motionX = buf.readDouble();
		motionY = buf.readDouble();
		motionZ = buf.readDouble();
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		var lv = ctx.getLevel();
		if(lv == null) return;
		lv.addParticle(options, x, y, z, motionX, motionY, motionZ);
	}
}