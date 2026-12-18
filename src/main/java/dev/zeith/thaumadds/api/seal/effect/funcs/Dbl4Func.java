package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.program.ArgType;

@FunctionalInterface
public interface Dbl4Func
		extends IWrappedFunction
{
	double call(double a, double b, double c, double d);
	
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	@Override
	default ArgType[] getArgs()
	{
		return new ArgType[] {ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE};
	}
	
	@Override
	default double call(Object[] args)
	{
		return call(
				IWrappedFunction.dbl(args, 0),
				IWrappedFunction.dbl(args, 1),
				IWrappedFunction.dbl(args, 2),
				IWrappedFunction.dbl(args, 3)
		);
	}
}