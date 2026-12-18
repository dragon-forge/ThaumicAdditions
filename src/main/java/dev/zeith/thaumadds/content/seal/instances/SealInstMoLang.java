package dev.zeith.thaumadds.content.seal.instances;

import com.google.common.collect.ImmutableMap;
import dev.zeith.lzvm.jvm.*;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.seal.effect.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectMoLang;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;

public class SealInstMoLang
		extends SealEffectInstance<SealEffectMoLang>
		implements IServerTickingSealInstance
{
	public final LzExpression onWork;
	public final @Unmodifiable Map<LzVarOp, LzExpression> variables;
	
	public SealInstMoLang(ISealEntity seal, SealEffectMoLang config)
	{
		super(seal, config);
		onWork = createExpression(config.onWork());
		ImmutableMap.Builder<LzVarOp, LzExpression> variables = ImmutableMap.builder();
		var q = seal.getSealQuery();
		for(var e : config.variables().entrySet())
			variables.put(q.findVar(e.getKey().variable()), createExpression(e.getValue()));
		this.variables = variables.build();
	}
	
	@Override
	public void registerFunctions(IFunctionRegistry registry)
	{
		registry.registerd("seal.molang.work", ticks ->
				{
					stayWorking();
					workTimeout = (int) ticks;
					return LzMath.coerce(ticks > 0);
				}
		);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0) return;
		for(var e : variables.entrySet())
			e.getKey().set(e.getValue().get());
		onWork.get();
	}
}