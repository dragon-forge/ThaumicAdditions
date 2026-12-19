package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.content.tile.TileArcaneSeal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class S2CPacketSyncQuery
		implements IPacket
{
	protected BlockPos pos;
	protected CompoundTag tag;
	
	public S2CPacketSyncQuery(BlockPos pos, CompoundTag tag)
	{
		this.pos = pos;
		this.tag = tag;
	}
	
	public S2CPacketSyncQuery()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeBlockPos(pos);
		buf.writeNbt(tag);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		pos = buf.readBlockPos();
		tag = buf.readNbt();
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		var l = ctx.getLevel();
		if(l == null) return;
		if(l.getBlockEntity(pos) instanceof TileArcaneSeal seal)
			seal.acceptQuery(tag);
	}
}