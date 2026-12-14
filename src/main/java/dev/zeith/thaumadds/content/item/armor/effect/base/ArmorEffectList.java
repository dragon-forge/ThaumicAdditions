package dev.zeith.thaumadds.content.item.armor.effect.base;

import com.mojang.serialization.Codec;
import lombok.*;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;
import java.util.stream.Stream;

@Builder(toBuilder = true)
public record ArmorEffectList(@Unmodifiable @Singular List<Holder<ArmorEffect>> effects)
{
	public static final ArmorEffectList EMPTY = new ArmorEffectList(List.of());
	public static final Codec<ArmorEffectList> CODEC = ArmorEffect.BY_ID_CODEC.listOf().xmap(ArmorEffectList::new, ArmorEffectList::effects);
	public static final StreamCodec<RegistryFriendlyByteBuf, ArmorEffectList> STREAM_CODEC = ArmorEffect.STREAM_CODEC.apply(ByteBufCodecs.list(32)).map(ArmorEffectList::new, ArmorEffectList::effects);
	
	@SafeVarargs
	public static ArmorEffectList of(Holder<ArmorEffect>... effects)
	{
		return new ArmorEffectList(List.of(effects));
	}
	
	public static ArmorEffectList of(ArmorEffect... effects)
	{
		return new ArmorEffectList(Stream
				.of(effects)
				.map(ArmorEffectManager.ARMOR_EFFECT_REGISTRY::wrapAsHolder)
				.toList()
		);
	}
	
	public static class ArmorEffectListBuilder
	{
		public ArmorEffectListBuilder effectDirect(ArmorEffect effect)
		{
			return effect(ArmorEffectManager.ARMOR_EFFECT_REGISTRY.wrapAsHolder(effect));
		}
	}
}