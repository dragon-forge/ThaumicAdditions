package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.content.seal.instances.SealInstPortal;
import dev.zeith.thaumadds.init.SealEffectsTA;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.zeith.hammerlib.net.*;
import org.zeith.hammerlib.util.world.WorldSnapshot;

@MainThreaded
public class S2CPacketSyncPortalTerrain
		implements IPacket
{
	protected BlockPos pos;
	protected WorldSnapshot snapshot;
	
	public S2CPacketSyncPortalTerrain(BlockPos pos, WorldSnapshot snapshot)
	{
		this.pos = pos;
		this.snapshot = snapshot;
	}
	
	public S2CPacketSyncPortalTerrain()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeBlockPos(this.pos);
		WorldSnapshot.STREAM_CODEC.encode(buf, this.snapshot);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		this.pos = buf.readBlockPos();
		this.snapshot = WorldSnapshot.STREAM_CODEC.decode(buf);
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		var l = ctx.getLevel();
		if(l == null) return;
		if(!(l.getBlockEntity(pos) instanceof ISealEntity s))
			return;
		s.withRuntime(sr ->
		{
			SealInstPortal inst = sr.getInstance(SealEffectsTA.PORTAL, SealInstPortal.class);
			if(inst != null) inst.remoteViewArea = snapshot;
		});
	}
}