package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.aspect.effect.IAspectEffect;
import dev.zeith.thaumadds.content.data.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.*;

@EventBusSubscriber
public final class DataMapsTA
{
	public static final DataMapType<IAspect, IAspectEffect> ASPECT_EFFECTS = DataMapType
			.builder(InfoTA.id("aspect_effects"), IAspect.REGISTRY_KEY, IAspectEffect.CODEC)
			.synced(IAspectEffect.CODEC, true)
			.build();
	
	public static final DataMapType<Item, AddendumUnlockEntry> ADDENDUM_UNLOCKING = DataMapType
			.builder(InfoTA.id("addendum_unlocking"), Registries.ITEM, AddendumUnlockEntry.CODEC)
			.build();
	
	public static final DataMapType<Enchantment, ShadowEnchantmentInfo> SHADOW_ENCHANTMENTS = DataMapType
			.builder(InfoTA.id("shadow_enchantments"), Registries.ENCHANTMENT, ShadowEnchantmentInfo.CODEC)
			.synced(ShadowEnchantmentInfo.CODEC, true)
			.build();
	
	public static final DataMapType<EntityType<?>, EntityDualColorInfo> DUAL_COLOR_INFO = DataMapType
			.builder(InfoTA.id("dual_color_info"), Registries.ENTITY_TYPE, EntityDualColorInfo.CODEC)
			.synced(EntityDualColorInfo.CODEC, true)
			.build();
	
	@SubscribeEvent
	public static void registerDataMapTypes(RegisterDataMapTypesEvent e)
	{
		e.register(ADDENDUM_UNLOCKING);
		e.register(ASPECT_EFFECTS);
		e.register(SHADOW_ENCHANTMENTS);
		e.register(DUAL_COLOR_INFO);
	}
}