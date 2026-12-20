package dev.zeith.thaumadds.net;

import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import org.zeith.hammerlib.api.forge.StreamCodecs;
import org.zeith.hammerlib.net.*;

public class S2CPacketTeleportTransformingVelocity
		implements IPacket
{
	public Matrix4f source, dest;
	public ClientboundPlayerPositionPacket packet;
	
	public S2CPacketTeleportTransformingVelocity(Matrix4f source, Matrix4f dest, ClientboundPlayerPositionPacket packet)
	{
		this.source = source;
		this.dest = dest;
		this.packet = packet;
	}
	
	public S2CPacketTeleportTransformingVelocity()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		ClientboundPlayerPositionPacket.STREAM_CODEC.encode(buf, packet);
		StreamCodecs.MATRIX_4F.encode(buf, source);
		StreamCodecs.MATRIX_4F.encode(buf, dest);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		packet = ClientboundPlayerPositionPacket.STREAM_CODEC.decode(buf);
		source = StreamCodecs.MATRIX_4F.decode(buf);
		dest = StreamCodecs.MATRIX_4F.decode(buf);
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		var mc = Minecraft.getInstance();
		var player = mc.player;
		var net = mc.getConnection();
		if(net == null || player == null) return;
		var dm = transformVelocity(player.getDeltaMovement(), source, dest);
		packet.handle(net);
		player.setDeltaMovement(dm);
	}
	
	public static Vec3 transformVelocity(Vec3 motion, Matrix4f sourceMat, Matrix4f destMat)
	{
		Matrix4f invSrc = sourceMat.invert(new Matrix4f());
		Vector3f velocity = new Vector3f((float) motion.x, (float) motion.y, (float) motion.z);
		invSrc.transformDirection(velocity);
		velocity.y += 0.15F;
		destMat.transformDirection(velocity);
		return new Vec3(velocity.x, velocity.y, velocity.z);
	}
}