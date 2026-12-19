package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectHydrateSoil;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.FarmlandWaterManager;
import net.neoforged.neoforge.common.ticket.AABBTicket;

public class SealInstHydrateSoil
		extends SealEffectInstance<SealEffectHydrateSoil>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected AABBTicket ticket;
	
	public SealInstHydrateSoil(ISealEntity seal, SealEffectHydrateSoil config)
	{
		super(seal, config);
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % 20 != 0 && ticket != null && cursor.volume > 0) return;
		defineWorkingArea();
		stayWorking();
		if((ticket == null || !ticket.axisAlignedBB.equals(cursor.boundary())) && checkCondition())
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
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}