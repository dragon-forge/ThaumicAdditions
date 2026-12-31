package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.compat.base.ISubLevelCheckerAbility;
import org.zeith.hammerlib.compat.base.Ability;

public interface CompatAbilitiesTA
{
	Ability<ISubLevelCheckerAbility> SUB_LEVEL_CHECKER = new Ability<>(ISubLevelCheckerAbility.class);
}