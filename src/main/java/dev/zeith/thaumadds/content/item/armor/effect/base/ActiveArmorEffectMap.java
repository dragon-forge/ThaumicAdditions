package dev.zeith.thaumadds.content.item.armor.effect.base;

import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect.IAttributeRegistry;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.function.*;

public record ActiveArmorEffectMap(
		@Unmodifiable Object2BooleanMap<Holder<ArmorEffect>> effects,
		Function<EquipmentSlotGroup, ItemAttributeModifiers> modifiers
)
		implements TooltipComponent
{
	private static final StreamCodec<RegistryFriendlyByteBuf, Object2BooleanMap<Holder<ArmorEffect>>> MAP_STREAM_CODEC = ByteBufCodecs.map(Object2BooleanOpenHashMap::new, ArmorEffect.STREAM_CODEC, ByteBufCodecs.BOOL);
	
	public static final ActiveArmorEffectMap EMPTY = new ActiveArmorEffectMap(Object2BooleanMaps.emptyMap());
	public static final Codec<ActiveArmorEffectMap> CODEC = ExtraCodecs.object2BooleanMap(ArmorEffect.BY_ID_CODEC).xmap(ActiveArmorEffectMap::new, ActiveArmorEffectMap::effects);
	public static final StreamCodec<RegistryFriendlyByteBuf, ActiveArmorEffectMap> STREAM_CODEC = MAP_STREAM_CODEC.map(ActiveArmorEffectMap::new, ActiveArmorEffectMap::effects);
	
	public ActiveArmorEffectMap(@Unmodifiable Object2BooleanMap<Holder<ArmorEffect>> effects)
	{
		this(effects, Util.memoize(computeFromEffects(effects)));
	}
	
	@Override
	public boolean equals(Object o)
	{
		if(!(o instanceof ActiveArmorEffectMap that)) return false;
		return Objects.equals(effects, that.effects);
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hashCode(effects);
	}
	
	@Override
	public String toString()
	{
		return "ActiveArmorEffectMap{" +
				"instances=" + effects +
				'}';
	}
	
	public ActiveArmorEffectMap withMissing(ArmorEffectList list)
	{
		if(list.effects().isEmpty()) return this;
		Set<Holder<ArmorEffect>> toAdd = new HashSet<>(0);
		for(Holder<ArmorEffect> e : list.effects())
		{
			if(effects.containsKey(e)) continue;
			toAdd.add(e);
		}
		if(toAdd.isEmpty()) return this;
		
		Object2BooleanMap<Holder<ArmorEffect>> effects = new Object2BooleanOpenHashMap<>();
		for(Holder<ArmorEffect> effect : list.effects()) effects.put(effect, true);
		for(Holder<ArmorEffect> add : toAdd) effects.put(add, true);
		return new ActiveArmorEffectMap(Object2BooleanMaps.unmodifiable(effects));
	}
	
	public static ActiveArmorEffectMap allActive(ArmorEffectList list)
	{
		Object2BooleanMap<Holder<ArmorEffect>> effects = new Object2BooleanOpenHashMap<>();
		for(Holder<ArmorEffect> effect : list.effects()) effects.put(effect, true);
		return new ActiveArmorEffectMap(Object2BooleanMaps.unmodifiable(effects));
	}
	
	public ActiveArmorEffectMap toggle(Holder<ArmorEffect> effect)
	{
		var changed = new Object2BooleanOpenHashMap<>(effects());
		boolean enabled = !changed.getBoolean(effect);
		changed.put(effect, enabled);
		return new ActiveArmorEffectMap(Object2BooleanMaps.unmodifiable(changed));
	}
	
	public void tick(ItemStack stack, LivingEntity entity)
	{
		for(Object2BooleanMap.Entry<Holder<ArmorEffect>> e : effects.object2BooleanEntrySet())
		{
			if(e.getBooleanValue())
				e.getKey().value().onArmorTick(entity, stack);
		}
	}
	
	public static Function<EquipmentSlotGroup, ItemAttributeModifiers> computeFromEffects(Object2BooleanMap<Holder<ArmorEffect>> effects)
	{
		return group ->
		{
			var b = ItemAttributeModifiers.builder();
			IAttributeRegistry reg = (holder, modifier) -> b.add(holder, modifier, group);
			for(var entry : effects.object2BooleanEntrySet())
			{
				if(!entry.getBooleanValue()) continue;
				var h = entry.getKey();
				if(!h.isBound()) continue;
				h.value().addAttributes(reg);
			}
			return b.build();
		};
	}
	
	public <T> void forEachActive(Class<T> baseT, Consumer<T> handler)
	{
		for(Object2BooleanMap.Entry<Holder<ArmorEffect>> e : effects.object2BooleanEntrySet())
		{
			ArmorEffect fx;
			if(e.getBooleanValue() && baseT.isInstance(fx = e.getKey().value()))
				handler.accept(baseT.cast(fx));
		}
	}
	
	public boolean isActive(ArmorEffect effect)
	{
		return !effects.isEmpty() && effects.getBoolean(ArmorEffectManager.ARMOR_EFFECT_REGISTRY.wrapAsHolder(effect));
	}
	
	public boolean isActive(Holder<ArmorEffect> effect)
	{
		return !effects.isEmpty() && effects.getBoolean(effect);
	}
}