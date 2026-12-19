package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectRedstone;
import net.minecraft.server.level.ServerLevel;

public class SealInstRedstoneSignal
		extends SealEffectInstance<SealEffectRedstone>
		implements IServerTickingSealInstance
{
	public final LzExpression value;
	
	public SealInstRedstoneSignal(ISealEntity seal, SealEffectRedstone config)
	{
		super(seal, config);
		value = createExpression(config.value());
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0) return;
		seal.setEmittedRedstoneSignal(checkCondition() ? Math.round((float) value.get()) : 0);
	}
}