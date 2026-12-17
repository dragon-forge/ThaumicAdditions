package dev.zeith.thaumadds.api.seal.effect;

import net.minecraft.server.level.ServerLevel;

public interface IServerTickingSealInstance
		extends ISealEffectInstanceBase
{
	default void updateServer(ServerLevel level) {}
}