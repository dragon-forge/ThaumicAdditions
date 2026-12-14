package dev.zeith.thaumadds.util.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.*;

public record StoredItem(Holder<Item> item, int count, DataComponentPatch patch)
{
	public static final StoredItem EMPTY = new StoredItem(Items.AIR.builtInRegistryHolder(), 0, DataComponentPatch.EMPTY);
	public static final Codec<StoredItem> CODEC = ItemStack.OPTIONAL_CODEC.xmap(StoredItem::new, StoredItem::stack);
	public static final StreamCodec<RegistryFriendlyByteBuf, StoredItem> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.map(StoredItem::new, StoredItem::stack);
	
	public StoredItem(ItemStack stack)
	{
		this(stack.getItemHolder(), stack.getCount(), stack.getComponentsPatch());
	}
	
	public ItemStack stack()
	{
		return new ItemStack(item, count, patch);
	}
}