package dev.zeith.thaumadds.client;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.client.model.JarItemSpecialRenderer;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import dev.zeith.thaumadds.*;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.client.color.*;
import dev.zeith.thaumadds.client.dev.DevResourcePack;
import dev.zeith.thaumadds.client.render.entity.*;
import dev.zeith.thaumadds.client.render.hud.*;
import dev.zeith.thaumadds.client.render.item.*;
import dev.zeith.thaumadds.client.screen.*;
import dev.zeith.thaumadds.client.screen.tome.GuiSealTome;
import dev.zeith.thaumadds.client.screen.tooltip.ClientTooltipAspectGrid;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import dev.zeith.thaumadds.content.block.*;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.content.tooltip.TooltipAspectGrid;
import dev.zeith.thaumadds.init.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.proxy.IClientProxy;
import org.zeith.hammerlib.client.adapter.ResourcePackAdapter;
import org.zeith.hammerlib.util.mcf.ModHelper;

import java.util.*;

public class ClientProxyTA
		extends CommonProxyTA
		implements IClientProxy
{
	@Override
	public void setup(IEventBus modBus)
	{
		super.setup(modBus);
		
		modBus.addListener(this::itemColors);
		modBus.addListener(this::blockColors);
		modBus.addListener(this::registerItemExts);
		modBus.addListener(this::registerGuis);
		modBus.addListener(this::registerTooltip);
		modBus.addListener(this::registerEntityRenderers);
		modBus.addListener(this::registerAtlases);
		modBus.addListener(this::registerHuds);
		NeoForge.EVENT_BUS.addListener(this::reloadTags);
		
		if(ModHelper.inDev())
		{
			var devPack = DevResourcePack.create();
			if(devPack != null)
			{
				ResourcePackAdapter.registerResourcePack(devPack);
				ThaumicAdditions.log.info("ThaumicAdditions dev resource pack has been registered.");
			} else
				ThaumicAdditions.log.error("Failed to locate src/main/resources/");
		}
	}
	
	@Override
	public void openSealGlobe(ISealEntity seal)
	{
		List<Holder<IAspect>> shownAspects = new ArrayList<>(seal.maxSymbols());
		for(int i = 0; i < seal.maxSymbols(); i++)
			shownAspects.add(seal.getSymbol(i).orElse(null));
		Minecraft.getInstance().setScreen(new GuiSealGlobe().setup(shownAspects, seal.maxSymbols(), seal.getDescription()));
	}
	
	@Override
	public void openSealTome(Level level, @Nullable Holder<SealCombination> openCombination)
	{
		Minecraft.getInstance().execute(() ->
		{
			Minecraft.getInstance().setScreen(new GuiSealTome(level).select(openCombination != null && openCombination.isBound() ? openCombination.value() : null));
		});
	}
	
	private void registerHuds(RegisterGuiLayersEvent e)
	{
		e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, GuiLayersTA.SEAL_GLOBE, GuiBlend.alphaBlendedLayer(new SealGlobeHudOverlay()));
	}
	
	private void registerAtlases(RegisterMaterialAtlasesEvent e)
	{
		e.register(SheetsTA.SHADOW_ENCHANTMENT_ATLAS, InfoTA.id("shadow_enchantments"));
	}
	
	private void registerTooltip(RegisterClientTooltipComponentFactoriesEvent e)
	{
		e.register(TooltipAspectGrid.class, ClientTooltipAspectGrid::of);
	}
	
	private void registerGuis(RegisterMenuScreensEvent e)
	{
		e.register(ContainerTypesTA.CRYSTAL_BAG, GuiCrystalBag::new);
		e.register(ContainerTypesTA.ESSENTIA_PISTOL, GuiEssentiaPistol::new);
		e.register(ContainerTypesTA.VOID_ANVIL, GuiVoidAnvil::new);
		e.register(ContainerTypesTA.CHESTER, GuiChester::new);
	}
	
	private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers e)
	{
		e.registerEntityRenderer(EntitiesTA.CHESTER, RendererChester::new);
		e.registerEntityRenderer(EntitiesTA.ESSENTIA_SHOT, NoopRenderer::new);
		e.registerEntityRenderer(EntitiesTA.MITHMINITE_SCYTHE_PROJECTILE, RendererMithminiteScythe::new);
		e.registerEntityRenderer(EntitiesTA.BLUE_WOLF, RendererBlueWolf::new);
	}
	
	private void reloadTags(TagsUpdatedEvent e)
	{
		if(e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED)
		{
			BlockLightContainer.resetAll();
		}
	}
	
	private void registerItemExts(RegisterClientExtensionsEvent e)
	{
		e.registerItem(new ExtBEWLR(JarItemSpecialRenderer::new),
				BlocksTA.BRASS_JAR.asItem(), BlocksTA.THAUMIUM_JAR.asItem(), BlocksTA.ELDRITCH_JAR.asItem(),
				BlocksTA.MITHRILLIUM_JAR.asItem(), BlocksTA.ADAMINITE_JAR.asItem(), BlocksTA.MITHMINITE_JAR.asItem()
		);
		
		e.registerItem(new ExtBEWLR(ISTEREssentiaPistol::new), ItemsTA.ESSENTIA_PISTOL);
	}
	
	private void itemColors(RegisterColorHandlersEvent.Item e)
	{
		CrystalAspectTint aspect = new CrystalAspectTint();
		e.register(aspect, BlocksTA.CRYSTAL_BLOCK, BlocksTA.CRYSTAL_LAMP, ItemsTA.VIS_POD);
		
		SecondLayerAspectTint secondLayerAspect = new SecondLayerAspectTint();
		e.register(secondLayerAspect, ItemsTA.VIS_SEEDS, ItemsTA.SEAL_SYMBOL);
		e.register(new SecondLayerDyeTint(BlockArcaneSeal.DEFAULT_DYE_COLOR), BlocksTA.ARCANE_SEAL);
		e.register(ItemsTA.ENTITY_CELL::getColor, ItemsTA.ENTITY_CELL);
		
		e.register(ItemVisSalt::getItemColor, ItemsTA.VIS_SALT);
		e.register(BlockArcaneCake::getCakeColor, BlocksTA.ARCANE_CAKE);
	}
	
	private void blockColors(RegisterColorHandlersEvent.Block e)
	{
		BlockColor tintedTile = (pState, pLevel, pPos, pTintIndex) ->
		{
			if(pLevel.getBlockEntity(pPos) instanceof ITintedTile tcb)
				return tcb.getTint(pTintIndex);
			return 0xFFFFFFFF;
		};
		
		e.register(tintedTile, BlocksTA.CRYSTAL_BLOCK, BlocksTA.VIS_CROP, BlocksTA.ARCANE_CAKE, BlocksTA.CRYSTAL_LAMP, BlocksTA.ARCANE_SEAL);
	}
}