package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface SoundsTA
{
	Holder<SoundEvent> SCROLLING = TTSounds.TICKS;
	Holder<SoundEvent> CLICKING = TTSounds.CLACK;
	
	@RegistryName("essentia_pistol_shoot")
	SoundEvent ESSENTIA_PISTOL_SHOOT = SoundEvent.createVariableRangeEvent(InfoTA.id("essentia_pistol_shoot"));
	
	@RegistryName("shadow_beam")
	SoundEvent SHADOW_BEAM = SoundEvent.createVariableRangeEvent(InfoTA.id("shadow_beam"));
	
	@RegistryName("mithminite_scythe")
	SoundEvent MITHMINITE_SCYTHE = SoundEvent.createVariableRangeEvent(InfoTA.id("mithminite_scythe"));
	
	@RegistryName("rune_set")
	SoundEvent RUNE_SET = SoundEvent.createVariableRangeEvent(InfoTA.id("rune_set"));
	
	@RegistryName("portal_open")
	SoundEvent PORTAL_OPEN = SoundEvent.createVariableRangeEvent(InfoTA.id("portal_open"));
	
	@RegistryName("portal_close")
	SoundEvent PORTAL_CLOSE = SoundEvent.createVariableRangeEvent(InfoTA.id("portal_close"));
}