package dev.zeith.thaumadds.content.item.armor.effect.base;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.tooltip.ClientArmorEffectMap;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.net.C2SPacketToggleArmorEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.zeith.hammerlib.net.Network;

@EventBusSubscriber(Dist.CLIENT)
public class ClientArmorEffectManager
{
	public static final ResourceLocation EFFECT_ATLAS = SheetsTA.ARMOR_EFFECT_ATLAS;
	
	public static Material getIcon(ArmorEffect effect)
	{
		return new Material(EFFECT_ATLAS, effect.getTextureName());
	}
	
	@SubscribeEvent
	public static void onScroll(ScreenEvent.MouseScrolled.Pre event)
	{
		if(!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
		var slot = screen.getSlotUnderMouse();
		if(slot == null || !isInteractibleSlot(slot, screen.getMenu())) return;
		
		var map = slot.getItem().getOrDefault(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS, ActiveArmorEffectMap.EMPTY);
		if(ClientArmorEffectMap.scroll(map, (int) Math.signum(event.getScrollDeltaY())))
		{
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundsTA.SCROLLING, 1.2F));
			event.setCanceled(true);
		}
	}
	
	@SubscribeEvent
	public static void onRightClick(ScreenEvent.MouseButtonPressed.Pre event)
	{
		if(event.getButton() != 1 || !(event.getScreen() instanceof AbstractContainerScreen<?> screen)) return;
		var slot = screen.getSlotUnderMouse();
		if(slot == null || !isInteractibleSlot(slot, screen.getMenu())) return;
		
		ItemStack stack = slot.getItem();
		var map = stack.get(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS);
		if(map == null || map.effects().isEmpty()) return;
		var selected = ClientArmorEffectMap.selectedEffect(map);
		if(selected == null) return;
		var effect = selected.value();
		
		int slotIndex = screen.getMenu().slots.indexOf(slot);
		if(slotIndex == -1) return;
		
		Network.sendToServer(new C2SPacketToggleArmorEffect(slotIndex, effect.getRegistryName()));
		ClientArmorEffectMap.toggle(stack, Minecraft.getInstance().player);
		event.setCanceled(true);
	}
	
	@SubscribeEvent
	public static void registerAtlas(RegisterMaterialAtlasesEvent e)
	{
		e.register(EFFECT_ATLAS, InfoTA.id("armor_effects"));
	}
	
	@SubscribeEvent
	public static void registerTooltips(RegisterClientTooltipComponentFactoriesEvent e)
	{
		e.register(ActiveArmorEffectMap.class, ClientArmorEffectMap::new);
	}
	
	public static boolean isInteractibleSlot(Slot slot, AbstractContainerMenu menu)
	{
		if(menu instanceof CreativeModeInventoryScreen.ItemPickerMenu picker)
			return picker.canTakeItemForPickAll(ItemStack.EMPTY, slot);
		return true;
	}
}