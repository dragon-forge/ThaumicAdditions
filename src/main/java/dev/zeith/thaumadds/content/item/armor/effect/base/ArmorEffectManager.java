package dev.zeith.thaumadds.content.item.armor.effect.base;

import dev.zeith.lzvm.jvm.LzMath;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.ArmorEffectsTA;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import org.jetbrains.annotations.NotNull;
import org.zeith.api.registry.MappedRegistryBuilder;
import org.zeith.hammerlib.api.registrars.Registrar;

import java.util.function.Consumer;

@EventBusSubscriber
public class ArmorEffectManager
{
	public static final Registrar<DataComponentType<ArmorEffectList>> ALL_ARMOR_EFFECTS = Registrar.dataComponentType(b -> b
			.persistent(ArmorEffectList.CODEC)
			.networkSynchronized(ArmorEffectList.STREAM_CODEC)
	);
	public static final Registrar<DataComponentType<ActiveArmorEffectMap>> ACTIVE_ARMOR_EFFECTS = Registrar.dataComponentType(b -> b
			.persistent(ActiveArmorEffectMap.CODEC)
			.networkSynchronized(ActiveArmorEffectMap.STREAM_CODEC)
	);
	public static final Registry<ArmorEffect> ARMOR_EFFECT_REGISTRY = new MappedRegistryBuilder<>(ArmorEffect.class, ArmorEffect.REGISTRY_KEY).sync(true).create();
	
	public static @NotNull ActiveArmorEffectMap getActiveMapFixing(ItemStack stack)
	{
		var map = stack.get(ACTIVE_ARMOR_EFFECTS);
		var all = stack.get(ALL_ARMOR_EFFECTS);
		if(map == null && all == null) return ActiveArmorEffectMap.EMPTY;
		if(map == null)
		{
			map = ActiveArmorEffectMap.allActive(all);
			stack.set(ACTIVE_ARMOR_EFFECTS, map);
			return map;
		}
		if(all == null) return map;
		var missed = map.withMissing(all);
		if(missed != map) stack.set(ACTIVE_ARMOR_EFFECTS, missed);
		return missed;
	}
	
	public static boolean isActive(ItemStack stack, ArmorEffect effect)
	{
		return stack.getOrDefault(ACTIVE_ARMOR_EFFECTS, ActiveArmorEffectMap.EMPTY).isActive(effect);
	}
	
	public static boolean isWearingAny(LivingEntity ent, ArmorEffect effect)
	{
		for(ItemStack armor : ent.getArmorSlots())
			if(isActive(armor, effect))
				return true;
		return false;
	}
	
	public static boolean isWearingAll(LivingEntity ent, ArmorEffect effect)
	{
		for(ItemStack armor : ent.getArmorSlots())
			if(!isActive(armor, effect))
				return false;
		return true;
	}
	
	public static int countWearing(LivingEntity ent, ArmorEffect effect)
	{
		int c = 0;
		for(ItemStack armor : ent.getArmorSlots())
			if(isActive(armor, effect))
				++c;
		return c;
	}
	
	public static <T> void forEachActive(LivingEntity ent, Class<T> baseT, Consumer<T> callback)
	{
		for(ItemStack armor : ent.getArmorSlots())
		{
			var s = armor.get(ACTIVE_ARMOR_EFFECTS);
			if(s != null) s.forEachActive(baseT, callback);
		}
	}
	
	@SubscribeEvent
	public static void onNewRegistries(NewRegistryEvent e)
	{
		e.register(ARMOR_EFFECT_REGISTRY);
	}
	
	@SubscribeEvent
	public static void onComponentModification(ModifyDefaultComponentsEvent e)
	{
		var itr = e.getAllItems().filter(IHasArmorEffects.class::isInstance).iterator();
		while(itr.hasNext())
		{
			var it = itr.next();
			
			e.modify(it, b ->
					{
						var listBuilder = ArmorEffectList.builder();
						((IHasArmorEffects) it).gatherAllEffects(listBuilder);
						
						var list = listBuilder.build();
						var effectMap = ActiveArmorEffectMap.allActive(list);
						
						b.set(ACTIVE_ARMOR_EFFECTS.get(), effectMap);
						b.set(ALL_ARMOR_EFFECTS.get(), list);
					}
			);
		}
	}
	
	private static final ResourceLocation MITHMINITE_HEALTH_ATTRIBUTE = InfoTA.id("mithminite_health");
	
	@SubscribeEvent
	public static void onPlayerTick(PlayerTickEvent.Pre e)
	{
		Player pl = e.getEntity();
		if(!(pl instanceof ServerPlayer sp) || pl.tickCount % 5 != 0) return;
		applyPermanent(MITHMINITE_HEALTH_ATTRIBUTE, sp, ArmorEffectsTA.MITHMINITE_HEALTH, countWearing(pl, ArmorEffectsTA.MITHMINITE_HEALTH));
	}
	
	public static void applyPermanent(ResourceLocation latentAttrId, ServerPlayer player, AttributeArmorEffect attrEffect, int count)
	{
		AttributeInstance inst = player.getAttribute(attrEffect.getAttribute());
		if(inst == null) return;
		AttributeModifier am = inst.getModifier(latentAttrId);
		double currentAmount = am != null ? am.amount() : 0.0;
		double amt = attrEffect.getAmount() * count;
		if(Math.abs(currentAmount - amt) < LzMath.EPS) return;
		if(Math.abs(amt) < LzMath.EPS)
			inst.removeModifier(latentAttrId);
		else
			inst.addOrReplacePermanentModifier(new AttributeModifier(latentAttrId, amt, attrEffect.getOperation()));
	}
}