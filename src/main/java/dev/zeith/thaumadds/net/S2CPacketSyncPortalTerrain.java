package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.content.seal.instances.SealInstPortal;
import dev.zeith.thaumadds.init.SealEffectsTA;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class S2CPacketSyncPortalTerrain
		implements IPacket
{
	protected BlockPos pos;
	protected CompoundTag worldNbt;
	
	public S2CPacketSyncPortalTerrain(BlockPos pos, CompoundTag world)
	{
		this.pos = pos;
		this.worldNbt = world;
	}
	
	public S2CPacketSyncPortalTerrain()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeBlockPos(this.pos);
		buf.writeNbt(worldNbt);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		this.pos = buf.readBlockPos();
		this.worldNbt = (CompoundTag) buf.readNbt(NbtAccounter.unlimitedHeap());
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
			if(inst != null)
			{
				inst.remoteViewArea.clear();
				inst.remoteViewArea.deserializeNBT(l.registryAccess(), worldNbt);
			}
		});
	}
}