package dev.zeith.thaumadds.client.screen.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.*;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.*;

public class ClientArmorEffectMap
		implements ClientTooltipComponent
{
	protected final ActiveArmorEffectMap map;
	private static final ResourceLocation SLOT = ResourceLocation.withDefaultNamespace("container/slot");
	private static final Map<List<ResourceLocation>, Integer> SELECTIONS = new HashMap<>();
	private final List<Holder<ArmorEffect>> effects;
	
	public ClientArmorEffectMap(ActiveArmorEffectMap map)
	{
		this.map = map;
		this.effects = orderedEffects(map);
	}
	
	private static List<Holder<ArmorEffect>> orderedEffects(ActiveArmorEffectMap map)
	{
		return map.effects().keySet().stream().sorted(Comparator.comparing(holder -> holder.value().getRegistryName())).toList();
	}
	
	public static Holder<ArmorEffect> selectedEffect(ActiveArmorEffectMap map)
	{
		List<Holder<ArmorEffect>> ordered = orderedEffects(map);
		return ordered.isEmpty() ? null : ordered.get(selectedIndex(map));
	}
	
	public MutableComponent getSelectedEffectName()
	{
		int selected = selection();
		var effect = effects.get(selected);
		var enabled = map.isActive(effect);
		return effect.value().getName(Minecraft.getInstance().player, enabled);
	}
	
	@Override
	public int getHeight()
	{
		return effects.isEmpty() ? 0 : 36;
	}
	
	@Override
	public int getWidth(Font pFont)
	{
		return Math.max(effects.size() * 18, effects.isEmpty() ? 0 : pFont.width(getSelectedEffectName()));
	}
	
	@Override
	public void renderImage(Font pFont, final int pX, final int pY, GuiGraphics pGuiGraphics)
	{
		if(effects.isEmpty()) return;
		
		RenderSystem.enableBlend();
		
		int selected = selection();
		for(int i = 0; i < effects.size(); i++)
		{
			int x = pX + i * 18;
			boolean enabled = map.isActive(effects.get(i));
			
			pGuiGraphics.setColor(enabled ? 0.5F : 1.0F, enabled ? 1.0F : 0.5F, 0.5F, 1.0F);
			pGuiGraphics.blitSprite(SLOT, x, pY, 18, 18);
			pGuiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
			
			ArmorEffect effect = effects.get(i).value();
			pGuiGraphics.blit(x + 1, pY + 1, 0, 16, 16, ClientArmorEffectManager.getIcon(effect).sprite());
			
			if(i == selected)
			{
				AbstractContainerScreen.renderSlotHighlight(pGuiGraphics, x + 1, pY + 1, 0);
				RenderSystem.enableBlend();
			}
		}
		
		RenderSystem.disableBlend();
	}
	
	@Override
	public void renderText(Font pFont, int pMouseX, int pMouseY, Matrix4f pMatrix, MultiBufferSource.BufferSource pBufferSource)
	{
		if(effects.isEmpty()) return;
		pFont.drawInBatch(getSelectedEffectName(), pMouseX, pMouseY + 21, 0xFFFFFFFF, false, pMatrix, pBufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
	}
	
	private int selection()
	{
		return selectedIndex(map);
	}
	
	public static int selectedIndex(ActiveArmorEffectMap map)
	{
		synchronized(SELECTIONS)
		{
			return Math.floorMod(SELECTIONS.getOrDefault(selectionKey(map), 0), Math.max(1, map.effects().size()));
		}
	}
	
	private static List<ResourceLocation> selectionKey(ActiveArmorEffectMap map)
	{
		return map.effects().keySet().stream().map(holder -> holder.value().getRegistryName()).sorted().toList();
	}
	
	public static boolean scroll(ActiveArmorEffectMap map, int delta)
	{
		if(map.effects().isEmpty()) return false;
		synchronized(SELECTIONS)
		{
			List<ResourceLocation> key = selectionKey(map);
			SELECTIONS.put(key, Math.floorMod(SELECTIONS.getOrDefault(key, 0) - Integer.signum(delta), map.effects().size()));
			if(SELECTIONS.size() > 1)
				SELECTIONS.keySet().removeIf(k -> !key.equals(k));
		}
		return true;
	}
	
	public static void toggle(ItemStack stack, Player player)
	{
		ActiveArmorEffectMap old = stack.get(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS);
		if(old == null || old.effects().isEmpty()) return;
		int selected = selectedIndex(old);
		var effects = orderedEffects(old);
		Holder<ArmorEffect> effect = effects.get(selected);
		
		boolean pActive = old.isActive(effect);
		if(pActive)
			effect.value().onEffectDisabled(player, stack);
		else
			effect.value().onEffectEnabled(player, stack);
		
		ActiveArmorEffectMap replacement = old.toggle(effect);
		stack.set(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS, replacement);
		synchronized(SELECTIONS)
		{
			SELECTIONS.put(selectionKey(replacement), selected);
		}
	}
}