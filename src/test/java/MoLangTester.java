import dev.zeith.lzvm.jvm.*;
import dev.zeith.lzvm.molang.compiler.MoLangCompiler;
import dev.zeith.lzvm.molang.expression.MLExpression;
import dev.zeith.lzvm.program.LzProgramBody;
import dev.zeith.thaumadds.util.QuerySerializable;

import java.util.*;

public class MoLangTester
{
	static IClassDefiner CLASS_LOADER = new LzJVM.LzClassLoader();
	static final LzJvmCompiler JVM_COMPILER = new LzJvmCompiler();
	static final MoLangCompiler MOLANG_COMPILER = new MoLangCompiler();
	static QuerySerializable q = new QuerySerializable(null, () ->
	{
		System.out.println("Store has changed!");
	}
	);
	
	public static void main(String[] args)
	{
		dumpQuery();
		
		var state = expr("v.pollute += math.random_integer(1, 20) == 1");
		var release = expr("t.cached_pollution = v.pollute; v.pollute = 0; t.cached_pollution * 0.15");
		
		for(int i = 0; i < 32; i++)
		{
			System.out.println("Work " + i);
			state.get();
			dumpQuery();
		}
		
		System.out.println("Dumping " + release.get());
		dumpQuery();
		
		System.out.println("Dumping " + release.get());
		dumpQuery();
	}
	
	static LzExpression expr(String str)
	{
		return parse(str).instantiate(q);
	}
	
	public static LzFactory parse(String expression)
	{
		// Constant expressions don't need caching since they don't involve any class generation.
		ArrayList<MLExpression> parsed = MOLANG_COMPILER.parse(expression);
		if(parsed.size() == 1)
		{
			OptionalDouble exp = parsed.get(0).asOptimizedDouble();
			if(exp.isPresent()) return new ConstantExpression(exp.getAsDouble());
		}
		
		LzProgramBody program = MOLANG_COMPILER.compile(parsed);
		try
		{
			return LzJVM.compile(JVM_COMPILER, program, 0, CLASS_LOADER);
		} catch(VerifyError e)
		{
			System.out.println("Failed to compile " + program.disassemble(false) + "; Emitting zero constant!");
			e.printStackTrace(System.out);
			return new ConstantExpression(0);
		}
	}
	
	static void dumpQuery()
	{
		System.out.println("Q: " + q.serializeNBT(null));
	}
}