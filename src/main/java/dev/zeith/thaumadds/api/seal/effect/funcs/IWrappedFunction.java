package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.op.LzCallOp;
import dev.zeith.lzvm.program.ArgType;
import dev.zeith.lzvm.vm.LzVM;

public sealed interface IWrappedFunction
		extends LzCallOp
		permits DblXFunc, Dbl1Func, Dbl2Func, Dbl3Func, Dbl4Func
{
	ArgType[] getArgs();
	
	ArgType getReturnType();
	
	static double get(Object[] args, int idx)
	{
		return idx < args.length ? LzVM.coerce(args[idx]) : 0.0;
	}
}