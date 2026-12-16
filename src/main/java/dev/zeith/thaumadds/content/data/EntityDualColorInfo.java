package dev.zeith.thaumadds.content.data;

import com.google.common.collect.ImmutableMap;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.init.DataMapsTA;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.SpawnEggItem;
import org.jetbrains.annotations.*;
import org.zeith.hammerlib.api.forge.CodecsHL;

import java.util.*;

public record EntityDualColorInfo(int primary, int secondary)
{
	public static final EntityDualColorInfo FALLBACK = new EntityDualColorInfo(0xA4A4A4, 0xE6E6E6);
	
	public static final Codec<EntityDualColorInfo> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(
					CodecsHL.HEX_INT_CODEC.fieldOf("primary").forGetter(EntityDualColorInfo::primary),
					CodecsHL.HEX_INT_CODEC.fieldOf("secondary").forGetter(EntityDualColorInfo::secondary)
			).apply(instance, EntityDualColorInfo::new)
	);
	
	private static Map<ResourceKey<EntityType<?>>, EntityDualColorInfo> COLOR_CACHE_BY_SPAWN_EGG;
	
	@NotNull
	public static EntityDualColorInfo getInfo(Holder<EntityType<?>> type)
	{
		var data = type.getData(DataMapsTA.DUAL_COLOR_INFO);
		if(data != null) return data;
		return getCache().getOrDefault(type.getKey(), FALLBACK);
	}
	
	private static @Unmodifiable Map<ResourceKey<EntityType<?>>, EntityDualColorInfo> getCache()
	{
		if(COLOR_CACHE_BY_SPAWN_EGG != null) return COLOR_CACHE_BY_SPAWN_EGG;
		
		ImmutableMap.Builder<ResourceKey<EntityType<?>>, EntityDualColorInfo> b = ImmutableMap.builder();
		
		for(var h : BuiltInRegistries.ITEM.asHolderIdMap())
		{
			if(h.value() instanceof SpawnEggItem item)
			{
				var type = item.getType(item.getDefaultInstance());
				var holder = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type);
				var info = new EntityDualColorInfo(item.getColor(0), item.getColor(1));
				b.put(Objects.requireNonNull(holder.getKey(), () -> "unregistered entity type (holder.getKey() == null) for item " + item + " (" + h.getKey().location() + ")"), info);
			}
		}
		
		return COLOR_CACHE_BY_SPAWN_EGG = b.build();
	}
}