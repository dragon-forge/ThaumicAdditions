package dev.zeith.thaumadds.mixins;

import dev.zeith.lzvm.molang.compiler.MoLangCompiler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.zeith.hammeranims.core.molang.MolangExpressionParser;

@Mixin(MolangExpressionParser.class)
public interface MolangExpressionParserAccessor
{
	@Accessor("MOLANG_COMPILER")
	static MoLangCompiler getCompiler()
	{
		throw new UnsupportedOperationException();
	}
}