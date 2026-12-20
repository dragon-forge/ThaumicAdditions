package dev.zeith.thaumadds.net;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.*;
import net.neoforged.api.distmarker.*;
import org.zeith.hammerlib.net.*;

@MainThreaded
public class S2CPacketUISound
		implements IPacket
{
	protected Holder<SoundEvent> sound;
	protected SoundSource source;
	protected float pitch;
	
	public S2CPacketUISound(Holder<SoundEvent> sound, SoundSource source, float pitch)
	{
		this.sound = sound;
		this.source = source;
		this.pitch = pitch;
	}
	
	public S2CPacketUISound(SoundEvent sound, SoundSource source, float pitch)
	{
		this(Holder.direct(sound), source, pitch);
	}
	
	public S2CPacketUISound()
	{
	}
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		SoundEvent.STREAM_CODEC.encode(buf, sound);
		buf.writeEnum(source);
		buf.writeFloat(pitch);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		sound = SoundEvent.STREAM_CODEC.decode(buf);
		source = buf.readEnum(SoundSource.class);
		pitch = buf.readFloat();
	}
	
	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientExecute(PacketContext ctx)
	{
		var snd = new SimpleSoundInstance(
				sound.value().getLocation(),
				source,
				0.25F,
				pitch,
				SoundInstance.createUnseededRandom(),
				false,
				0,
				SoundInstance.Attenuation.NONE,
				0.0,
				0.0,
				0.0,
				true
		);
		Minecraft.getInstance().getSoundManager().play(snd);
	}
}