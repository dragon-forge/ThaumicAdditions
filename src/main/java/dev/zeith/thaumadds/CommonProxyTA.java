package dev.zeith.thaumadds;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.LootContextParamSetsTA;
import dev.zeith.thaumadds.mixins.LootContextParamSetsAccessor;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.zeith.hammerlib.api.proxy.IProxy;

public class CommonProxyTA
		implements IProxy
{
	public void setup(IEventBus modBus)
	{
		modBus.addListener(this::commonSetup);
	}
	
	public void openSealGlobe(ISealEntity seal)
	{
	}
	
	public void openSealTome(Level level)
	{
	}
	
	protected void commonSetup(FMLCommonSetupEvent e)
	{
		e.enqueueWork(() ->
				LootContextParamSetsTA.register(LootContextParamSetsAccessor.getRegistry()::put)
		);
	}
}