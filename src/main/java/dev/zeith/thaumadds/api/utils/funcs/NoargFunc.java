package dev.zeith.thaumadds.api.utils.funcs;

import dev.zeith.lzvm.program.ArgType;

@FunctionalInterface
public interface NoargFunc
		extends IWrappedFunction
{
	double call();
	
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	@Override
	default ArgType[] getArgs()
	{
		return new ArgType[] { };
	}
	
	@Override
	default double call(Object[] args)
	{
		return call();
	}
}