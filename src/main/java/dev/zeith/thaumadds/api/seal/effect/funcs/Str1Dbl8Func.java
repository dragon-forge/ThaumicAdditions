package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.program.ArgType;

@FunctionalInterface
public interface Str1Dbl8Func
		extends IWrappedFunction
{
	double call(String s1, double d1, double d2, double d3, double d4, double d5, double d6, double d7, double d8);
	
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	@Override
	default ArgType[] getArgs()
	{
		return new ArgType[] {ArgType.STRING, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE, ArgType.DOUBLE};
	}
	
	@Override
	default double call(Object[] args)
	{
		return call(
				IWrappedFunction.str(args, 0),
				IWrappedFunction.dbl(args, 1),
				IWrappedFunction.dbl(args, 2),
				IWrappedFunction.dbl(args, 3),
				IWrappedFunction.dbl(args, 4),
				IWrappedFunction.dbl(args, 5),
				IWrappedFunction.dbl(args, 6),
				IWrappedFunction.dbl(args, 7),
				IWrappedFunction.dbl(args, 8)
		);
	}
}