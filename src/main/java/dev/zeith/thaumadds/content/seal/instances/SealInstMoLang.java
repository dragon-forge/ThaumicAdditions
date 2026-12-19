package dev.zeith.thaumadds.content.seal.instances;

import com.google.common.collect.ImmutableMap;
import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectMoLang;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;

public class SealInstMoLang
		extends SealEffectInstance<SealEffectMoLang>
		implements IServerTickingSealInstance, IClientTickingSealInstance
{
	public final @Unmodifiable Map<LzVarOp, LzExpression> variables;
	
	public SealInstMoLang(ISealEntity seal, SealEffectMoLang config)
	{
		super(seal, config);
		ImmutableMap.Builder<LzVarOp, LzExpression> variables = ImmutableMap.builder();
		var q = seal.getSealQuery();
		for(var e : config.variables().entrySet())
			variables.put(q.findVar(e.getKey().variable()), createExpression(e.getValue()));
		this.variables = variables.build();
	}
	
	protected void update()
	{
		if(seal.tickCount() % config.interval() != 0 || !checkCondition()) return;
		for(var e : variables.entrySet())
			e.getKey().set(e.getValue().get());
		onWork.get();
	}
	
	@Override
	public void updateClient(Level level)
	{
		if(config.tickClient())
			update();
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(config.tickServer())
			update();
	}
}