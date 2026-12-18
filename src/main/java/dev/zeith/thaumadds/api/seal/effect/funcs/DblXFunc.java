package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.program.ArgType;

import java.util.Arrays;

public non-sealed interface DblXFunc
		extends IWrappedFunction
{
	@Override
	default ArgType getReturnType()
	{
		return ArgType.DOUBLE;
	}
	
	static DblXFunc wrap(int argCount, DblXFunCaller caller)
	{
		ArgType[] arr = new ArgType[argCount];
		Arrays.fill(arr, ArgType.DOUBLE);
		return new DblXFunc()
		{
			@Override
			public double call(Object[] args)
			{
				double[] argsd = new double[args.length];
				return caller.call(argsd);
			}
			
			@Override
			public ArgType[] getArgs()
			{
				return arr;
			}
		};
	}
	
	@FunctionalInterface
	interface DblXFunCaller
	{
		double call(double[] args);
	}
}