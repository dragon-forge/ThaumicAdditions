package dev.zeith.thaumadds.api.utils.funcs;

@FunctionalInterface
public interface IFunctionRegistry
{
	void accept(String name, IWrappedFunction function);
	
	default void register(String name, NoargFunc function)
	{
		accept(name, function);
	}
	
	default void register(String name, Str1Dbl8Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Str1Dbl2Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Dbl3Str1Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Dbl1Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Dbl2Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Dbl3Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, Dbl4Func function)
	{
		accept(name, function);
	}
	
	default void register(String name, int argCount, DblXFunc.DblXFunCaller caller)
	{
		accept(name, DblXFunc.wrap(argCount, caller));
	}
}