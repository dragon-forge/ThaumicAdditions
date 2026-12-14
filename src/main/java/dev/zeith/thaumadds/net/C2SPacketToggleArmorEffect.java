package dev.zeith.thaumadds.net;

import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import lombok.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.zeith.hammerlib.net.*;

@MainThreaded
@NoArgsConstructor
@AllArgsConstructor
public class C2SPacketToggleArmorEffect
		implements IPacket
{
	protected int slot;
	protected ResourceLocation effect;
	
	@Override
	public void write(RegistryFriendlyByteBuf buf)
	{
		buf.writeVarInt(slot);
		buf.writeResourceLocation(effect);
	}
	
	@Override
	public void read(RegistryFriendlyByteBuf buf)
	{
		slot = buf.readVarInt();
		effect = buf.readResourceLocation();
	}
	
	@Override
	public void serverExecute(PacketContext ctx)
	{
		var player = ctx.getSender();
		if(player == null || slot < 0 || slot >= player.containerMenu.slots.size()) return;
		var slot = player.containerMenu.getSlot(this.slot);
		ItemStack stack = slot.getItem();
		if(!(stack.getItem() instanceof IHasArmorEffects)) return;
		ActiveArmorEffectMap map = stack.get(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS);
		if(map == null) return;
		for(var entry : map.effects().object2BooleanEntrySet())
		{
			if(!entry.getKey().is(effect)) continue;
			
			boolean pActive = entry.getBooleanValue();
			
			stack.set(ArmorEffectManager.ACTIVE_ARMOR_EFFECTS, map.toggle(entry.getKey()));
			
			for(ItemStack worn : player.getArmorSlots())
			{
				if(worn != stack) continue;
				if(pActive) entry.getKey().value().onEffectDisabled(player, stack);
				else entry.getKey().value().onEffectEnabled(player, stack);
				break;
			}
			return;
		}
	}
}