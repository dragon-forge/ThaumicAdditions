package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.api.aspect.effect.AspectEffectType;
import dev.zeith.thaumadds.api.seal.SealCombination;
import dev.zeith.thaumadds.api.seal.display.ISealDisplayType;
import dev.zeith.thaumadds.api.seal.effect.SealEffectType;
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
	public static final Registry<SealEffectType<?, ?>> SEAL_EFFECT_TYPES = new MappedRegistryBuilder<>(SealEffectType.class, SealEffectType.REGISTRY_KEY).sync(true).create();
	public static final Registry<ISealDisplayType> SEAL_DISPLAY_TYPES = new MappedRegistryBuilder<>(ISealDisplayType.class, ISealDisplayType.REGISTRY_KEY).sync(true).create();
	public static final Registry<ArmorEffect> ARMOR_EFFECTS = ArmorEffectManager.ARMOR_EFFECT_REGISTRY;
	
	@SubscribeEvent
	public static void newRegistries(NewRegistryEvent e)
	{
		e.register(ASPECT_EFFECT_TYPES);
		e.register(SEAL_EFFECT_TYPES);
		e.register(SEAL_DISPLAY_TYPES);
	}
	
	@SubscribeEvent
	public static void newDatapackRegistries(DataPackRegistryEvent.NewRegistry e)
	{
		e.dataPackRegistry(SealCombination.REGISTRY_KEY, SealCombination.CODEC, SealCombination.CODEC);
	}
}