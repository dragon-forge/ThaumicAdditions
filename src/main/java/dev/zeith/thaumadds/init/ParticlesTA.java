package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTColorParticleType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.zeith.hammerlib.annotations.*;

import java.util.function.Function;

@SimplyRegister
public interface ParticlesTA
{
	@RegistryName("aura_disperser")
	TTColorParticleType AURA_DISPERSER = new TTColorParticleType();
	
	@RegistryName("essentia_shot")
	TTColorParticleType ESSENTIA_SHOT = new TTColorParticleType();
	
	@RegistryName("tinted_item_crack")
	ParticleType<ItemParticleOption> TINTED_ITEM_CRACK = create(false, ItemParticleOption::codec, ItemParticleOption::streamCodec);
	
	@SuppressWarnings("AnonymousClassesInsideSimplyRegisters")
	private static <T extends ParticleOptions> ParticleType<T> create(
			boolean pOverrideLimitter,
			final Function<ParticleType<T>, MapCodec<T>> pCodecGetter,
			final Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> pStreamCodecGetter
	)
	{
		return new ParticleType<T>(pOverrideLimitter)
		{
			@Override
			public MapCodec<T> codec()
			{
				return pCodecGetter.apply(this);
			}
			
			@Override
			public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec()
			{
				return pStreamCodecGetter.apply(this);
			}
		};
	}
}