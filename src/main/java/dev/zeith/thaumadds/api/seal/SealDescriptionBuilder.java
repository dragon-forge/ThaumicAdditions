package dev.zeith.thaumadds.api.seal;

import net.minecraft.network.chat.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SealDescriptionBuilder
{
	protected String description;
	protected List<Component> args;
	
	public SealDescriptionBuilder(String description, List<Component> args)
	{
		this.description = description;
		this.args = args;
	}
	
	public SealDescriptionBuilder setDescription(String description)
	{
		this.description = description;
		return this;
	}
	
	public SealDescriptionBuilder addArg(Component arg)
	{
		this.args.add(arg);
		return this;
	}
	
	public SealDescriptionBuilder addArgs(List<Component> args)
	{
		this.args.addAll(args);
		return this;
	}
	
	public boolean hasArgs()
	{
		return !this.args.isEmpty();
	}
	
	public @NotNull MutableComponent build()
	{
		return Component.translatable(description, this.args.toArray(new Object[0]));
	}
}