package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.content.container.*;
import dev.zeith.thaumadds.content.item.ItemCrystalBag.OpenedBagInfo;
import dev.zeith.thaumadds.content.item.ItemEssentiaPistol;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.api.forge.ContainerAPI;
import org.zeith.hammerlib.core.adapter.menu.NetMenuType;

@SimplyRegister
public interface ContainerTypesTA
{
	@RegistryName("crystal_bag")
	NetMenuType<ContainerCrystalBag, OpenedBagInfo> CRYSTAL_BAG = ContainerAPI.createType(ContainerCrystalBag::new, OpenedBagInfo.STREAM_CODEC);
	
	@RegistryName("essentia_pistol")
	NetMenuType<ContainerEssentiaPistol, ItemEssentiaPistol.OpenedPistolInfo> ESSENTIA_PISTOL = ContainerAPI.createType(ContainerEssentiaPistol::new, ItemEssentiaPistol.OpenedPistolInfo.STREAM_CODEC);
	
	@RegistryName("void_anvil")
	NetMenuType<ContainerVoidAnvil, BlockPos> VOID_ANVIL = ContainerAPI.createType(ContainerVoidAnvil::new, BlockPos.STREAM_CODEC);
	
	@RegistryName("chester")
	NetMenuType<ContainerChester, Integer> CHESTER = ContainerAPI.createType(
			(windowId, playerInv, entityId) -> new ContainerChester(windowId, playerInv, playerInv.player.level().getEntity(entityId)),
			ByteBufCodecs.VAR_INT
	);
}