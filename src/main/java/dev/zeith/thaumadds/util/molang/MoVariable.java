package dev.zeith.thaumadds.util.molang;

import com.mojang.serialization.*;
import dev.zeith.lzvm.molang.expression.*;
import dev.zeith.thaumadds.mixins.MolangExpressionParserAccessor;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.function.Function;

@Slf4j
public record MoVariable(String variable)
{
	public static final Codec<MoVariable> CODEC = Codec.STRING.flatXmap(MoVariable::createAliased, MoVariable::encode);
	
	public static final Function<MoVariable, DataResult<MoVariable>> VARS_ONLY = mv ->
			mv.variable().startsWith("variable.")
			? DataResult.success(mv)
			: DataResult.error(() -> "Field '" + mv.variable() + "' has been declined: receptor only accepts 'variable.' namespace prefix", mv);
	
	public DataResult<String> encode()
	{
		return DataResult.success(variable());
	}
	
	public static DataResult<MoVariable> createAliased(String variable)
	{
		ArrayList<MLExpression> parse = MolangExpressionParserAccessor.getCompiler().parse(variable);
		if(parse.size() != 1)
		{
			log.warn("Unable to parse \"{}\" as variable: Must be only one expression", variable);
			return DataResult.error(() -> "Unable to parse \"" + variable + "\" as variable: Must be only one expression");
		}
		if(parse.getFirst() instanceof NameExpression n)
			return DataResult.success(new MoVariable(n.name));
		log.warn("Unable to parse {} as variable: The expression {} is not a variable name", variable, parse.getFirst());
		return DataResult.error(() -> "Unable to parse \"" + variable + "\" as variable: The expression " + parse.getFirst() + " is not a variable name", new MoVariable(variable));
	}
}