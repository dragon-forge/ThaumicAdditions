package dev.zeith.thaumadds.api.utils;

import dev.zeith.lzvm.op.*;
import dev.zeith.lzvm.program.LzCallInsn;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import lombok.extern.slf4j.Slf4j;
import org.zeith.hammeranims.api.animation.interp.Query;

import java.util.*;
import java.util.function.Consumer;

@Slf4j
public class ForwardingQuery
		extends Query
{
	protected final Query delegate;
	protected final Map<String, LzCallOp> functions = new HashMap<>();
	
	public ForwardingQuery(Query delegate)
	{
		this.delegate = delegate;
	}
	
	public ForwardingQuery withFunctions(Consumer<IFunctionRegistry> functions)
	{
		functions.accept(registerAllFunctions());
		return this;
	}
	
	public IFunctionRegistry registerAllFunctions()
	{
		unregisterFunctions();
		return (name, function) ->
		{
			if(name == null)
			{
				log.warn("Silently not adding unnamed function {}", function);
				return;
			}
			LzCallInsn call = new LzCallInsn(name, function.getReturnType(), function.getArgs());
			registerFunction(call, function);
		};
	}
	
	public void unregisterFunctions()
	{
		functions.clear();
	}
	
	public void registerFunction(LzCallInsn insn, LzCallOp op)
	{
		final String descriptor = insn.name + insn.descriptor;
		functions.put(descriptor, op);
	}
	
	@Override
	public LzVarOp findVar(String name)
	{
		var our = vars.get(name);
		if(our != null) return our;
		return delegate.findVar(name);
	}
	
	@Override
	public LzCallOp findCall(String name, String descriptor)
	{
		var our = functions.get(name + descriptor);
		if(our != null) return our;
		return delegate.findCall(name, descriptor);
	}
	
	public boolean hasOwnFunctions()
	{
		return !functions.isEmpty();
	}
}