package dev.zeith.thaumadds.net;

import com.leclowndu93150.thaumaturge.content.particle.SparkleParticleOptions;
import it.unimi.dsi.fastutil.ints.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.animal.Wolf;
import net.neoforged.api.distmarker.*;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.zeith.hammerlib.net.*;
import org.zeith.hammerlib.util.AABBUtils;

@MainThreaded
public class S2CPacketTransformWolf
		implements IPacket
{
	protected int id;
	
	public S2CPacketTransformWolf(int id)
	{
		this.id = id;
	}
	
	public S2CPacketTransformWolf()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeInt(id);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		id = buf.readInt();
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientExecute(PacketContext ctx)
	{
		ClintEventHandler.wolves.add(id);
	}
	
	@EventBusSubscriber(Dist.CLIENT)
	public static class ClintEventHandler
	{
		static IntSet wolves = new IntLinkedOpenHashSet();
		
		@SubscribeEvent
		public static void clientTick(ClientTickEvent.Pre e)
		{
			var lvl = Minecraft.getInstance().level;
			if(lvl == null)
			{
				wolves.clear();
				return;
			}
			
			wolves.removeIf(id ->
			{
				var ent = lvl.getEntity(id);
				if(!(ent instanceof Wolf wolf)) return true;
				
				var rng = wolf.getRandom();
				var aabb = ent.getBoundingBox().inflate(0.125);
				int amt = 2 + rng.nextInt(10);
				for(int i = 0; i < amt; ++i)
				{
					var pos = AABBUtils.randomPosWithin(aabb, rng);
					SparkleParticleOptions opts = new SparkleParticleOptions(0xFF_19FFFF, 1.0F, 0, 0.5F, 0.0F, 5 + rng.nextInt(5), false);
					lvl.addParticle(opts, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
				}
				
				return !ent.isAlive();
			});
		}
	}
}