package dev.zeith.thaumadds.content.aspect;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.api.aspect.AspectUnit;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.*;
import org.zeith.hammerlib.api.io.NBTSerializer;
import org.zeith.hammerlib.api.io.serializers.INBTSerializer;
import org.zeith.hammerlib.util.mcf.Resources;

@NBTSerializer(AspectUnit.class)
public class AspectUnitNBTSerializer
		implements INBTSerializer<AspectUnit>
{
	@Override
	public void serialize(HolderLookup.Provider provider, String key, @NotNull AspectUnit value, CompoundTag nbt)
	{
		var rkey = value.aspect().getKey();
		if(rkey == null) return;
		nbt.putString(key, rkey.location().toString());
	}
	
	@Override
	public @Nullable AspectUnit deserialize(HolderLookup.Provider provider, String key, CompoundTag nbt)
	{
		if(!nbt.contains(key, CompoundTag.TAG_STRING)) return null;
		var loc = Resources.locationOrNull(nbt.getString(key));
		if(loc == null) return null;
		var holder = provider.holder(ResourceKey.create(IAspect.REGISTRY_KEY, loc)).orElse(null);
		return new AspectUnit(holder);
	}
}