package dev.zeith.thaumadds.client.screen.flowgui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.zeith.thaumadds.init.SoundsTA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.client.flowgui.util.ScrollData;
import org.zeith.hammerlib.compat.jei.IJeiPluginHL;
import org.zeith.hammerlib.util.java.Cast;
import org.zeith.hammerlib.util.math.Point;

import java.util.List;
import java.util.function.*;

public abstract class GuiListObject16x<E extends GuiListObject16x<E, T>, T>
		extends GuiObject
{
	public int cols = 8;
	public int rows = 4;
	public int padding = 2;
	
	public boolean provideIngredient = true;
	public boolean hoverable = true;
	public boolean alwaysScrollable = false;
	
	public T hoveredItem = null;
	public Supplier<List<T>> items = Cast.constant(List.of());
	public BiConsumer<T, Integer> onClick = null;
	public int skipRows;
	
	public GuiListObject16x(String name)
	{
		super(name);
	}
	
	protected abstract void renderItem(Graphics gfx, int x, int y, T element);
	
	public abstract boolean drawTooltip(Font font, GuiGraphics pGuiGraphics, int pX, int pY, @Nullable Query context);
	
	protected Object getIngredient(T item)
	{
		return null;
	}
	
	protected E self()
	{
		return (E) this;
	}
	
	public E provideIngredient(boolean provideIngredient)
	{
		this.provideIngredient = provideIngredient;
		return self();
	}
	
	public E hoverable(boolean hoverable)
	{
		this.hoverable = hoverable;
		return self();
	}
	
	public E alwaysScrollable(boolean alwaysScrollable)
	{
		this.alwaysScrollable = alwaysScrollable;
		return self();
	}
	
	public E colCount(int cols)
	{
		this.cols = cols;
		size(this.cols * (16 + padding), this.rows * (16 + padding));
		return self();
	}
	
	public E rowCount(int rows)
	{
		this.rows = rows;
		size(this.cols * (16 + padding), this.rows * (16 + padding));
		return self();
	}
	
	public E padding(int padding)
	{
		this.padding = padding;
		size(this.cols * (16 + padding), this.rows * (16 + padding));
		return self();
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		hoveredItem = null;
		
		float mouseX = pos.relX(), mouseY = pos.relY();
		var g = gfx.gfx();
		
		var entries = this.items.get();
		if(entries == null) return;
		
		final int inset = padding / 2;
		final int gap = 16 + padding;
		
		if(skipRows > 0 && !entries.isEmpty() && skipRows * cols >= entries.size())
			--skipRows;
		
		for(int i = skipRows * cols, counter = 0, len = entries.size(); i < len; i++, counter++)
		{
			var entry = entries.get(i);
			
			int x = counter % cols;
			int y = counter / cols;
			
			if(y >= rows)
				break;
			
			int xPos = x * gap;
			int yPos = y * gap;
			
			renderItem(gfx, xPos + inset, yPos + inset, entry);
			
			if(mouseX >= xPos && mouseY >= yPos && mouseX < xPos + gap && mouseY < yPos + gap)
			{
				hoveredItem = entry;
				if(hoverable)
					AbstractContainerScreen.renderSlotHighlight(g, xPos + inset, yPos + inset, 0);
			}
		}
	}
	
	@Override
	protected boolean onKeyPressed(int keyCode, int scanCode, int modifiers)
	{
		if(provideIngredient && hoveredItem != null)
		{
			var jei = IJeiPluginHL.get();
			var k = jei.getRoleForKey(InputConstants.getKey(keyCode, scanCode));
			if(k != null)
			{
				var it = getIngredient(hoveredItem);
				if(it != null) k.sendToJei(it);
				return true;
			}
		}
		return super.onKeyPressed(keyCode, scanCode, modifiers);
	}
	
	@Override
	protected boolean onMouseScrolled(Point globalMousePos, MousePos pos, ScrollData delta)
	{
		if(alwaysScrollable || pos.isMouseWithin(this))
		{
			var aspects = this.items.get();
			int rows = Mth.ceil(aspects.size() / (float) this.cols);
			
			int pSkip = skipRows;
			if(delta.scrollY() < 0)
				skipRows = Math.max(0, Math.min(skipRows + 1, rows - this.rows));
			else
				skipRows = Math.max(0, skipRows - 1);
			
			if(skipRows != pSkip)
			{
				Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundsTA.SCROLLING, 1.1F));
				return true;
			}
		}
		
		return super.onMouseScrolled(globalMousePos, pos, delta);
	}
	
	@Override
	protected boolean onMouseClicked(Point globalMousePos, MousePos pos, int button, boolean fake)
	{
		if(onClick != null && hoveredItem != null && !fake)
			onClick.accept(hoveredItem, button);
		return super.onMouseClicked(globalMousePos, pos, button, fake);
	}
}