package dev.zeith.thaumadds.api.seal.effect;

import net.minecraft.world.level.Level;

public interface IClientTickingSealInstance
		extends ISealEffectInstanceBase
{
	default void updateClient(Level level) {}
}