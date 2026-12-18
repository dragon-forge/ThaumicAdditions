package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.program.ArgType;

@FunctionalInterface
public interface Dbl3Str1Func
		extends IWrappedFunction
{
	double call(double a, double b, double c, String s1);
	
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	@Override
	default ArgType[] getArgs()
	{
		return new ArgType[] {ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.STRING};
	}
	
	@Override
	default double call(Object[] args)
	{
		return call(
				IWrappedFunction.dbl(args, 0),
				IWrappedFunction.dbl(args, 1),
				IWrappedFunction.dbl(args, 2),
				IWrappedFunction.str(args, 3)
		);
	}
}