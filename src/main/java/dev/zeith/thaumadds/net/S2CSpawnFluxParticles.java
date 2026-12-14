package dev.zeith.thaumadds.net;

import com.leclowndu93150.thaumaturge.content.particle.TaintFumeParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.RandomSource;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class S2CSpawnFluxParticles
		implements IPacket
{
	protected long[] blockPositions;
	
	public S2CSpawnFluxParticles(long[] blockPositions)
	{
		this.blockPositions = blockPositions;
	}
	
	public S2CSpawnFluxParticles()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeVarInt(this.blockPositions.length);
		for(long pos : this.blockPositions) buf.writeLong(pos);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		blockPositions = new long[buf.readVarInt()];
		for(int i = 0; i < blockPositions.length; i++) blockPositions[i] = buf.readLong();
	}
	
	@Override
	public void clientExecute(PacketContext ctx)
	{
		RandomSource rng = RandomSource.create(System.nanoTime());
		
		var lev = ctx.getLevel();
		if(lev == null) return;
		
		for(long pos : blockPositions)
		{
			int x = BlockPos.getX(pos);
			int y = BlockPos.getY(pos);
			int z = BlockPos.getZ(pos);
			
			lev.addParticle(new TaintFumeParticleOptions(TaintFumeParticleOptions.RANDOM_COLOR, 0.75F),
					x + rng.nextDouble(), y + rng.nextDouble(), z + rng.nextDouble(),
					(rng.nextDouble() - rng.nextDouble()) / 10.0, (rng.nextDouble() - rng.nextDouble()) / 10.0, (rng.nextDouble() - rng.nextDouble()) / 10.0
			);
		}
	}
}