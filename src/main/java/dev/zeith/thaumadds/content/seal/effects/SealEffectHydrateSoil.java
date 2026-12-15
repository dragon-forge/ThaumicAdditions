package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.ticket.AABBTicket;
import org.zeith.hammerlib.api.io.NBTSerializable;

public class SealEffectHydrateSoil
		extends BaseSealEffectInstance
{
	protected final SealEffectHydrateSoilConfigured config;
	
	@NBTSerializable
	public final PosCursor cursor = new PosCursor();
	
	protected AABBTicket ticket;
	
	public SealEffectHydrateSoil(ISealEntity seal, SealEffectHydrateSoilConfigured config)
	{
		super(seal);
		this.config = config;
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % 10 != 0 && ticket != null) return;
		defineWorkingArea();
		if(ticket == null || !ticket.axisAlignedBB.equals(cursor.boundary()))
			setTicket(FarmlandWaterManager.addAABBTicket(level, cursor.boundary()));
	}
	
	public void setTicket(AABBTicket ticket)
	{
		if(this.ticket != null) this.ticket.invalidate();
		this.ticket = ticket;
	}
	
	@Override
	public void onUnload()
	{
		setTicket(null);
	}
	
	@Override
	public void dispose()
	{
		setTicket(null);
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		ISealEffectInstance.fromSealAndRange(cursor, seal, radius);
	}
	
	public record SealEffectHydrateSoilConfigured(int radius)
			implements ISealEffect
	{
		public static final MapCodec<SealEffectHydrateSoilConfigured> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
				.group(
						Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectHydrateSoilConfigured::radius)
				).apply(inst, SealEffectHydrateSoilConfigured::new)
		);
		
		@Override
		public ISealEffectType type()
		{
			return SealEffectsTA.HYDRATE_SOIL;
		}
		
		@Override
		public ISealEffectInstance createInstance(ISealEntity seal)
		{
			return new SealEffectHydrateSoil(seal, this);
		}
	}
}