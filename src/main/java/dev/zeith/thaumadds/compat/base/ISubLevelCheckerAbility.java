package dev.zeith.thaumadds.compat.base;

import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.init.CompatAbilitiesTA;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

@FunctionalInterface
public interface ISubLevelCheckerAbility
{
	boolean inSubLevel(Level level, BlockPos pos);
	
	static boolean isInSubLevel(Level level, BlockPos pos)
	{
		return ThaumicAdditions
				.compats()
				.getAbilities(CompatAbilitiesTA.SUB_LEVEL_CHECKER)
				.stream()
				.anyMatch(a -> a.inSubLevel(level, pos));
	}
}