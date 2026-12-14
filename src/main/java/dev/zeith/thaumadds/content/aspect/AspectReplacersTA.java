package dev.zeith.thaumadds.content.aspect;

import dev.zeith.thaumadds.api.aspect.IAspectReplacer;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;

public class AspectReplacersTA
{
	private static final List<IAspectReplacer> REPLACERS = new ArrayList<>();
	private static final List<IAspectReplacer> REPLACERS_VIEW = Collections.unmodifiableList(REPLACERS);
	
	private AspectReplacersTA() {}
	
	public static void register(List<IAspectReplacer> contributors)
	{
		REPLACERS.addAll(contributors);
	}
	
	@UnmodifiableView
	public static List<IAspectReplacer> all()
	{
		return REPLACERS_VIEW;
	}
}