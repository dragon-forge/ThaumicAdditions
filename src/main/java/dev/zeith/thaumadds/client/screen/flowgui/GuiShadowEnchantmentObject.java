package dev.zeith.thaumadds.client.screen.flowgui;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.zeith.thaumadds.content.data.ShadowEnchantmentInfo;
import dev.zeith.thaumadds.content.tooltip.TooltipAspectGrid;
import dev.zeith.thaumadds.init.*;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.client.flowgui.Graphics;

import java.util.*;

public class GuiShadowEnchantmentObject
		extends GuiListObject16x<GuiShadowEnchantmentObject, EnchantmentInstance>
{
	private static final Material UNKNOWN_ICON = new Material(SheetsTA.SHADOW_ENCHANTMENT_ATLAS, ShadowEnchantmentInfo.UNKNOWN_ICON);
	
	public GuiShadowEnchantmentObject(String name)
	{
		super(name);
	}
	
	@Override
	protected void renderItem(Graphics gfx, int x, int y, EnchantmentInstance element)
	{
		renderEnchantment(element.enchantment, gfx.gfx(), x, y, element.level);
	}
	
	@Override
	public boolean drawTooltip(Font font, GuiGraphics pGuiGraphics, int pX, int pY, @Nullable Query context)
	{
		if(hoveredItem != null)
		{
			int level = hoveredItem.level;
			var hovered = hoveredItem.enchantment;
			var mc = (level > 0 ? Enchantment.getFullname(hovered, level) : hovered.value().description()).copy();
			
			ShadowEnchantmentInfo shadow;
			TooltipAspectGrid grid = null;
			if(level > 0 && (shadow = hovered.getData(DataMapsTA.SHADOW_ENCHANTMENTS)) != null)
			{
				var list = shadow.getAspects(context, level);
				if(!list.isEmpty()) grid = new TooltipAspectGrid(list, 6, 3);
			}
			
			pGuiGraphics.renderTooltip(font, List.of(mc.withStyle(ChatFormatting.RESET)), Optional.ofNullable(grid), pX, pY);
			return true;
		}
		return false;
	}
	
	public static void renderEnchantment(Holder<Enchantment> ench, GuiGraphics graphics, int x, int y, int level)
	{
		var info = ench.getData(DataMapsTA.SHADOW_ENCHANTMENTS);
		if(info == null) return;
		
		var sprite = getSpriteFor(info.icon());
		
		RenderSystem.enableBlend();
		graphics.blit(x, y, 0, 16, 16, sprite);
		
		if(level > 0)
		{
			var com = Component.literal(Integer.toString(level));
			var p = graphics.pose();
			
			var font = Minecraft.getInstance().font;
			
			p.pushPose();
			p.translate(x + 15.5F - font.width(com) * 0.5F, y + 16.5F - font.lineHeight * 0.5F, 0);
			p.scale(0.5F, 0.5F, 0.5F);
			graphics.drawString(font, com, -1, 0, 0xFF000000, false);
			graphics.drawString(font, com, 1, 0, 0xFF000000, false);
			graphics.drawString(font, com, 0, 1, 0xFF000000, false);
			graphics.drawString(font, com, 0, -1, 0xFF000000, false);
			graphics.drawString(font, com, 0, 0, 0xFFFFFFFF, false);
			p.popPose();
		}
	}
	
	public static TextureAtlasSprite getSpriteFor(ResourceLocation iconLocation)
	{
		Material icon = iconLocation == null ? UNKNOWN_ICON : new Material(SheetsTA.SHADOW_ENCHANTMENT_ATLAS, iconLocation);
		var sprite = icon.sprite();
		if(Objects.equals(sprite.contents().name(), MissingTextureAtlasSprite.getLocation())) sprite = UNKNOWN_ICON.sprite();
		return sprite;
	}
}