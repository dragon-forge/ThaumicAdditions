package dev.zeith.thaumadds.client.screen.flowgui;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagRenderer;
import lombok.Setter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.client.flowgui.Graphics;

import java.util.*;

@Setter
public class GuiAspectListObject
		extends GuiListObject16x<GuiAspectListObject, AspectInstance>
{
	public boolean showCount;
	
	public GuiAspectListObject(String name)
	{
		super(name);
	}
	
	@Override
	protected void renderItem(Graphics gfx, int x, int y, AspectInstance element)
	{
		AspectTagRenderer.render(gfx.gfx(), Minecraft.getInstance().font, x, y, element.aspect(), showCount ? element.amount() : 0.0F, 0, 0.0, AspectTagRenderer.BlendMode.ALPHA, alphaValue, false);
	}
	
	@Override
	public boolean drawTooltip(Font font, GuiGraphics pGuiGraphics, int pX, int pY, @Nullable Query context)
	{
		if(hoveredItem != null && hoveredItem.aspect() != null)
		{
			var aspect = hoveredItem.aspect();
			var name = AspectComponents.name(aspect);
			if(showCount) name = name.append(" x" + hoveredItem.amount());
			pGuiGraphics.renderTooltip(font, List.of(
					name.withColor(aspect.value().color()),
							AspectComponents.description(aspect).withStyle(ChatFormatting.GRAY)
					), Optional.empty(), pX, pY
			);
			return true;
		}
		return false;
	}
	
	@Override
	protected Object getIngredient(AspectInstance item)
	{
		return item.withAmount(1);
	}
}