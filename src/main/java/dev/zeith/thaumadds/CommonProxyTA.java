package dev.zeith.thaumadds;

import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.init.LootContextParamSetsTA;
import dev.zeith.thaumadds.mixins.LootContextParamSetsAccessor;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.jetbrains.annotations.Nullable;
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
	
	public void openSealTome(Level level, @Nullable Holder<SealCombination> openCombination)
	{
	}
	
	protected void commonSetup(FMLCommonSetupEvent e)
	{
		e.enqueueWork(() ->
				LootContextParamSetsTA.register(LootContextParamSetsAccessor.getRegistry()::put)
		);
	}
}