import dev.zeith.lzvm.jvm.*;
import dev.zeith.lzvm.molang.compiler.MoLangCompiler;
import dev.zeith.lzvm.molang.expression.MLExpression;
import dev.zeith.lzvm.program.LzProgramBody;
import dev.zeith.thaumadds.util.QuerySerializable;
import dev.zeith.thaumadds.util.molang.MoExpression;

import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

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
		
		var complex = expr("PickupTest", "q.is_client_side && q.is_working && seal.item.exists && q.age % 3 == 0 ?: return 0",
				"t.dx = q.x - seal.item.x",
				"t.dy = q.y - seal.item.y",
				"t.dz = q.z - seal.item.z",
				"t.len = -0.15 / math.sqrt(t.dx * t.dx + t.dy * t.dy + t.dz * t.dz)",
				"seal.spawn_particle('minecraft:end_rod', seal.item.x, seal.item.y, seal.item.z, t.dx * t.len, t.dy * t.len, t.dz * t.len)"
		);
		
		System.out.println(complex.get());
		
		dumpQuery();

//		var state = expr("v.pollute += math.random_integer(1, 20) == 1");
//		var release = expr("t.cached_pollution = v.pollute; v.pollute = 0; t.cached_pollution * 0.15");
//
//		for(int i = 0; i < 32; i++)
//		{
//			System.out.println("Work " + i);
//			state.get();
//			dumpQuery();
//		}
//
//		System.out.println("Dumping " + release.get());
//		dumpQuery();
//
//		System.out.println("Dumping " + release.get());
//		dumpQuery();
	}
	
	static LzExpression expr(String name, String... str)
	{
		String out = MoExpression.collapse(Stream.of(str).map(MoExpression::new).toList()).expression();
		return parse(name, out).instantiate(q);
	}
	
	public static LzFactory parse(String name, String expression)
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
			byte[] bytecode = JVM_COMPILER.compile(name, program, 0);
			var d = Path.of("runs/molang");
			if(!Files.exists(d)) Files.createDirectories(d);
			Files.write(d.resolve(name + ".class"), bytecode);
			return (LzFactory) CLASS_LOADER.defineClass(bytecode).getDeclaredConstructor().newInstance();
		} catch(Throwable e)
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