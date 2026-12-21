package dev.zeith.thaumadds.client.screen;

import com.google.common.base.MoreObjects;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.api.aspect.AspectUnit;
import dev.zeith.thaumadds.client.screen.flowgui.FlowguiHelper;
import dev.zeith.thaumadds.content.container.ContainerGrowthChamber;
import dev.zeith.thaumadds.content.tile.*;
import dev.zeith.thaumadds.init.BlocksTA;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.zeith.hammerlib.annotations.RequireStencil;
import org.zeith.hammerlib.client.flowgui.GuiObject;
import org.zeith.hammerlib.client.flowgui.objects.GuiVirtualWorldObject;
import org.zeith.hammerlib.client.flowgui.objects.base.GuiStencilObject;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.*;
import org.zeith.hammerlib.util.world.VirtualWorld;

@IAdvancedGui.ApplyToJEI
@RequireStencil
@XmlFlowgui("growth_chamber")
public class GuiGrowthChamber
		extends FlowguiScreen<ContainerGrowthChamber>
{
	VirtualWorld world = new VirtualWorld();
	GuiVirtualWorldObject worldObj;
	TileGrowthChamber tile;
	public float prevAmount;
	public float fill;
	public float shift;
	public int tint;
	
	public GuiGrowthChamber(ContainerGrowthChamber ctr, Inventory playerInv, Component name)
	{
		super(ctr, playerInv, name);
		tile = ctr.getTile();
	}
	
	@Override
	protected void init()
	{
		super.init();
		FlowguiHelper.applyTags(root);
		
		var viewport = MoreObjects.firstNonNull(root.findByNameIgnoreCase("viewport"), new GuiObject("empty"));
		float w = viewport.getUnscaledWidth(), h = viewport.getUnscaledHeight();
		GuiStencilObject stencil = new GuiStencilObject("stencil");
		stencil.addStencil(GuiObject.create("boundary").rect(0xFFFFFFFF, w, h));
		configureCrystal();
		GuiVirtualWorldObject obj = new GuiVirtualWorldObject("world", world);
		obj.zoom = 2.0F;
		obj.pannable = false;
		obj.zoomable = false;
		obj.provideIngredient = false;
		stencil.addChild(obj.size(w, h));
		worldObj = obj;
		
		world.setBlock(BlockPos.ZERO.below(), TTBlocks.METAL_THAUMIUM_BLOCK.get().defaultBlockState());
		
		viewport.addChild(stencil.size(viewport.getUnscaledWidth(), viewport.getUnscaledHeight()));
	}
	
	@Override
	protected void containerTick()
	{
		prevAmount = tile.drainedVis;
		configureCrystal();
		super.containerTick();
	}
	
	public void configureCrystal()
	{
		var pos = BlockPos.ZERO;
		var st = world.getBlockState(pos);
		if(tile.slotAspect != null)
		{
			if(!st.is(BlocksTA.CRYSTAL_BLOCK))
				world.setBlock(pos, BlocksTA.CRYSTAL_BLOCK.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
			if(world.getBlockEntity(pos) instanceof TileVisHolder tcb)
				tcb.aspect = AspectUnit.of(tile.slotAspect);
		} else
		{
			if(st.is(BlocksTA.CRYSTAL_BLOCK))
				world.setBlock(pos, Blocks.AIR.defaultBlockState());
		}
	}
	
	@Override
	public void render(GuiGraphics pose, int mouseX, int mouseY, float partialTime)
	{
		fill = (prevAmount + (tile.drainedVis - prevAmount) * partialTime) / TileGrowthChamber.MAX_AURA_DRAIN;
		shift = (tile.ticksExisted + partialTime) % 256;
		
		tint = 0xFFFFFFFF;
		var aspect = tile.slotAspect;
		if(aspect != null && aspect.isBound()) tint = FastColor.ARGB32.opaque(aspect.value().color());
		
		super.render(pose, mouseX, mouseY, partialTime);
	}
	
	@Override
	protected void renderTooltip(GuiGraphics pGuiGraphics, int pX, int pY)
	{
		var stack = !this.menu.getCarried().isEmpty() ? ItemStack.EMPTY : worldObj.getItemFromHitResult();
		if(!stack.isEmpty() && !stack.is(TTItems.METAL_THAUMIUM_BLOCK))
		{
			pGuiGraphics.renderTooltip(this.font, this.getTooltipFromContainerItem(stack), stack.getTooltipImage(), stack, pX, pY);
			return;
		}
		
		super.renderTooltip(pGuiGraphics, pX, pY);
	}
}