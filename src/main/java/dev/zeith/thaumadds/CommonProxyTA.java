package dev.zeith.thaumadds;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.LootContextParamSetsTA;
import dev.zeith.thaumadds.mixins.LootContextParamSetsAccessor;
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
	
	public void openSealScreen(ISealEntity seal)
	{
	}
	
	protected void commonSetup(FMLCommonSetupEvent e)
	{
		e.enqueueWork(() ->
				LootContextParamSetsTA.register(LootContextParamSetsAccessor.getRegistry()::put)
		);
	}
}