package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.program.ArgType;

@FunctionalInterface
public interface Str1Dbl2Func
		extends IWrappedFunction
{
	double call(String s1, double a, double b);
	
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	@Override
	default ArgType[] getArgs()
	{
		return new ArgType[] {ArgType.STRING, ArgType.DOUBLE, ArgType.DOUBLE};
	}
	
	@Override
	default double call(Object[] args)
	{
		return call(
				IWrappedFunction.str(args, 0),
				IWrappedFunction.dbl(args, 1),
				IWrappedFunction.dbl(args, 2)
		);
	}
}