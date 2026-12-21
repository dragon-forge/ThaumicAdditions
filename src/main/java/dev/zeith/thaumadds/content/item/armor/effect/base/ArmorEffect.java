package dev.zeith.thaumadds.content.item.armor.effect.base;

import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.SoundsTA;
import lombok.Getter;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.*;
import net.minecraft.resources.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.zeith.hammerlib.api.fml.IRegisterListener;

public class ArmorEffect
		implements IRegisterListener
{
	public static final ResourceKey<Registry<ArmorEffect>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("armor_effects"));
	public static final Codec<Holder<ArmorEffect>> BY_ID_CODEC = RegistryFixedCodec.create(REGISTRY_KEY);
	public static final StreamCodec<RegistryFriendlyByteBuf, Holder<ArmorEffect>> STREAM_CODEC = ByteBufCodecs.holderRegistry(REGISTRY_KEY);
	
	private @Getter ResourceLocation registryName;
	private ResourceLocation sprite;
	private String descriptionId;
	
	@Override
	public void onPostRegistered(ResourceLocation id)
	{
		this.registryName = id;
	}
	
	public ResourceLocation getTextureName()
	{
		return sprite != null ? sprite : registryName;
	}
	
	public void onArmorTick(LivingEntity entity, ItemStack armorStack)
	{
	}
	
	public void onEffectEnabled(Player player, ItemStack armorStack)
	{
		player.playSound(SoundsTA.CLICKING.value(), 0.5F, 1.0F);
	}
	
	public void onEffectDisabled(Player player, ItemStack armorStack)
	{
		player.playSound(SoundsTA.CLICKING.value(), 0.5F, 1.0F);
	}
	
	public void addAttributes(IAttributeRegistry registry)
	{
	}
	
	public ArmorEffect withSprite(ResourceLocation sprite)
	{
		this.sprite = sprite;
		return this;
	}
	
	public ArmorEffect withDescriptionId(String descriptionId)
	{
		this.descriptionId = descriptionId;
		return this;
	}
	
	public MutableComponent getName(Player player, boolean enabled)
	{
		return Component.translatable(descriptionId != null ? descriptionId : registryName.toLanguageKey("armor_effect"))
		                .withStyle(enabled ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED);
	}
	
	public interface IAttributeRegistry
	{
		void add(Holder<Attribute> holder, AttributeModifier modifier);
	}
}