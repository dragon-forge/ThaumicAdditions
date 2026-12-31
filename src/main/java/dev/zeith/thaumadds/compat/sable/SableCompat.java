package dev.zeith.thaumadds.compat.sable;

import dev.ryanhcode.sable.companion.SableCompanion;
import dev.zeith.thaumadds.compat.base.*;
import dev.zeith.thaumadds.init.CompatAbilitiesTA;
import org.zeith.hammerlib.compat.base.*;

import java.util.Optional;

@BaseCompat.LoadCompat(compatType = TACompat.class, modid = "sable")
public class SableCompat
		extends TACompat
{
	public final ISubLevelCheckerAbility checker = (level, pos) -> SableCompanion.INSTANCE.getContaining(level, pos) != null;
	
	public SableCompat(CompatContext ctx)
	{
		super(ctx);
	}
	
	@Override
	public <R> Optional<R> getAbility(Ability<R> pAbility)
	{
		return pAbility == CompatAbilitiesTA.SUB_LEVEL_CHECKER ? pAbility.findIn(checker) : Optional.empty();
	}
}