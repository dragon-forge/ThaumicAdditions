package dev.zeith.thaumadds.api.seal.display;

import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.init.RegistriesTA;
import net.minecraft.util.RandomSource;

public interface ISealDisplay
{
	Codec<ISealDisplay> CODEC = Codec.lazyInitialized(() -> RegistriesTA.SEAL_DISPLAY_TYPES.byNameCodec().dispatch("type", ISealDisplay::type, ISealDisplayType::codec));
	
	ISealDisplayType type();
	
	default void clientTick(ISealEntity seal)
	{
	}
	
	default void animateTick(ISealEntity seal, RandomSource pRandom)
	{
	}
}