package dev.zeith.thaumadds.client.screen;

import com.google.common.collect.ImmutableList;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import dev.zeith.thaumadds.client.screen.flowgui.*;
import dev.zeith.thaumadds.content.container.ContainerShadowEnchanter;
import dev.zeith.thaumadds.init.SoundsTA;
import dev.zeith.thaumadds.net.C2SPacketSetShadowLevel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.enchantment.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;
import org.zeith.hammerlib.net.Network;

import java.util.*;

@XmlFlowgui("shadow_enchanter")
public class GuiShadowEnchanter
		extends FlowguiScreen<ContainerShadowEnchanter>
{
	GuiAspectListObject aspectBrowser;
	GuiShadowEnchantmentObject enchBrowser;
	
	public EnchantmentInstanceList applicableEnchants = new EnchantmentInstanceList(List.of());
	public AspectList aspects = AspectList.EMPTY;
	
	@Nullable
	public Holder<Enchantment> selected;
	
	public GuiShadowEnchanter(ContainerShadowEnchanter menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title);
		setApplicableEnchants(inventory.player);
	}
	
	public void setApplicableEnchants(Player player)
	{
		ImmutableList.Builder<EnchantmentInstance> builder = ImmutableList.builder();
		var tile = menu.getTile();
		var appl = tile.applicableEnchantments(player);
		for(Holder<Enchantment> ench : appl)
			builder.add(new EnchantmentInstance(ench, tile.enchants.getOrDefault(ench, 0)));
		applicableEnchants = new EnchantmentInstanceList(builder.build());
		
		if(selected != null && !appl.contains(selected))
			selected = null;
		
		AspectList shown;
		if(tile.infusing && tile.pending.get() != null)
			shown = tile.pending.get();
		else
			shown = tile.calculateAspects(player);
		aspects = AspectList.ofEntries(shown.sortedByAmount());
	}
	
	public void levelUpSelected()
	{
		if(selected != null)
			Network.sendToServer(new C2SPacketSetShadowLevel(selected, 1));
	}
	
	public void levelDownSelected()
	{
		if(selected != null)
			Network.sendToServer(new C2SPacketSetShadowLevel(selected, 2));
	}
	
	@Override
	protected void containerTick()
	{
		setApplicableEnchants(minecraft.player);
		super.containerTick();
	}
	
	@Override
	protected void init()
	{
		int prevScrollA = aspectBrowser != null ? aspectBrowser.skipRows : 0;
		int prevScrollE = enchBrowser != null ? enchBrowser.skipRows : 0;
		super.init();
		FlowguiHelper.applyTags(root);
		
		aspectBrowser = Objects.requireNonNull(root.findByNameIgnoreCase("aspect_browser", GuiAspectListObject.class), "Could not find aspect_browser");
		aspectBrowser.skipRows = prevScrollA;
		
		enchBrowser = Objects.requireNonNull(root.findByNameIgnoreCase("enchantment_browser", GuiShadowEnchantmentObject.class), "Could not find enchantment_browser");
		enchBrowser.onClick = (inst, btn) ->
		{
			if(btn == 0 && inst != null)
			{
				selected = inst.enchantment;
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundsTA.CLICKING, 1.0F));
			}
		};
		enchBrowser.skipRows = prevScrollE;
	}
	
	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
	{
		if(getFocused() == null)
			setFocused(root);
		super.render(graphics, mouseX, mouseY, partialTick);
		
		var tile = menu.getTile();
		
		if(selected != null)
		{
			GuiShadowEnchantmentObject.renderEnchantment(selected, graphics, leftPos + 152, topPos + 63, tile.enchants.getOrDefault(selected, 0));
			if(mouseX >= leftPos + 152 && mouseY >= topPos + 63 && mouseX < leftPos + 152 + 16 && mouseY < topPos + 63 + 16)
			{
				if(enchBrowser != null)
					enchBrowser.hoveredItem = new EnchantmentInstance(selected, tile.enchants.getOrDefault(selected, 0));
				renderSlotHighlight(graphics, leftPos + 152, topPos + 63, 0);
			}
		}
		
		Query context = tile.getQueryFor(minecraft.player);
		
		if(aspectBrowser != null && aspectBrowser.drawTooltip(font, graphics, mouseX, mouseY, context))
			return;
		if(enchBrowser != null && enchBrowser.drawTooltip(font, graphics, mouseX, mouseY, context))
			return;
	}
	
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY)
	{
		return root.mouseScrolled(mouseX, mouseY, scrollX, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}
}