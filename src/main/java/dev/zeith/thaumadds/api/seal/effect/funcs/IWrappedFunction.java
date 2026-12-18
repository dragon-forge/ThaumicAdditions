package dev.zeith.thaumadds.api.seal.effect.funcs;

import dev.zeith.lzvm.op.LzCallOp;
import dev.zeith.lzvm.program.ArgType;
import dev.zeith.lzvm.vm.LzVM;

import java.util.Objects;

public interface IWrappedFunction
		extends LzCallOp
{
	ArgType[] getArgs();
	
	ArgType getReturnType();
	
	static double dbl(Object[] args, int idx)
	{
		return idx < args.length ? LzVM.coerce(args[idx]) : 0.0;
	}
	
	static String str(Object[] args, int idx)
	{
		return idx < args.length ? Objects.toString(args[idx]) : "";
	}
}