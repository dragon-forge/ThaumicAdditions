package dev.zeith.thaumadds.api.seal.effect.funcs;

@FunctionalInterface
public interface IFunctionRegistry
{
	void register(String name, IWrappedFunction function);
	
	default void registerd(String name, Dbl1Func function)
	{
		register(name, function);
	}
	
	default void registerd(String name, Dbl2Func function)
	{
		register(name, function);
	}
	
	default void registerd(String name, Dbl3Func function)
	{
		register(name, function);
	}
	
	default void registerd(String name, Dbl4Func function)
	{
		register(name, function);
	}
	
	default void registerd(String name, int argCount, DblXFunc.DblXFunCaller caller)
	{
		register(name, DblXFunc.wrap(argCount, caller));
	}
}