package dev.zeith.thaumadds.init;

import com.mojang.brigadier.StringReader;
import dev.zeith.thaumadds.api.seal.ISealFunction;
import dev.zeith.thaumadds.api.utils.funcs.*;
import dev.zeith.thaumadds.net.S2CPacketSpawnParticle;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.net.*;
import org.zeith.hammerlib.util.mcf.Resources;

@SimplyRegister
public interface SealFunctionsTA
{
	@RegistryName("play_sound")
	ISealFunction PLAY_SOUND = seal -> (Str1Dbl2Func) (String sound, double volume, double pitch) ->
	{
		var parsed = Resources.locationOrNull(sound);
		if(parsed == null) return 0;
		Level level = seal.getSealLevel();
		var ref = level.registryAccess().holder(ResourceKey.create(Registries.SOUND_EVENT, parsed)).orElse(null);
		if(ref == null || volume <= 0.0) return 0;
		seal.playSound(ref.value(), (float) volume, (float) pitch);
		return 1;
	};
	
	@RegistryName("spawn_particles")
	ISealFunction SPAWN_PARTICLES = seal -> (Str1Dbl8Func) (String particle, double x, double y, double z, double count, double spreadX, double spreadY, double spreadZ, double speed) ->
	{
		Level level = seal.getSealLevel();
		
		try
		{
			ParticleOptions options = ParticleArgument.readParticle(new StringReader(particle), level.registryAccess());
			if(options == null) return 0;
			
			if(level instanceof ServerLevel sl)
			{
				int spawn = (int) Math.round(count);
				sl.sendParticles(options, x, y, z, spawn, spreadX, spreadY, spreadZ, speed);
				return spawn;
			}
		} catch(Exception e)
		{
			return 0;
		}
		
		return 1;
	};
	
	@RegistryName("spawn_particle")
	ISealFunction SPAWN_PARTICLE = seal -> (Str1Dbl6Func) (String particle, double x, double y, double z, double moveX, double moveY, double moveZ) ->
	{
		Level level = seal.getSealLevel();
		
		try
		{
			ParticleOptions options = ParticleArgument.readParticle(new StringReader(particle), level.registryAccess());
			if(options == null) return 0;
			
			if(level instanceof ServerLevel sl)
			{
				Network.sendToArea(new HLTargetPoint(x, y, z, 32.0, sl), new S2CPacketSpawnParticle(options, x, y, z, moveX, moveY, moveZ));
				return 1;
			} else
			{
				level.addParticle(options, x, y, z, moveX, moveY, moveZ);
			}
		} catch(Exception e)
		{
			return 0;
		}
		
		return 1;
	};
}