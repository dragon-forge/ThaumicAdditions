package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface EntityDataSerializersTA
{
	@RegistryName("aspect")
	EntityDataSerializer<Holder<IAspect>> ASPECT = EntityDataSerializer.forValueType(ByteBufCodecs.holderRegistry(IAspect.REGISTRY_KEY));
}