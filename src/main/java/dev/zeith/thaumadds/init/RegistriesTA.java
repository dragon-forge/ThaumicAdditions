package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.aspect.effect.AspectEffectType;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.core.Registry;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.*;
import org.zeith.api.registry.MappedRegistryBuilder;

@EventBusSubscriber
public class RegistriesTA
{
	public static final Registry<AspectEffectType> ASPECT_EFFECT_TYPES = new MappedRegistryBuilder<>(AspectEffectType.class, AspectEffectType.REGISTRY_KEY).sync(false).create();
	public static final Registry<ArmorEffect> ARMOR_EFFECTS = ArmorEffectManager.ARMOR_EFFECT_REGISTRY;
	
	@SubscribeEvent
	public static void newRegistries(NewRegistryEvent e)
	{
		e.register(ASPECT_EFFECT_TYPES);
	}
	
	@SubscribeEvent
	public static void newDatapackRegistries(DataPackRegistryEvent.NewRegistry e)
	{
	}
}