package dev.zeith.thaumadds.content.item.armor.effect;

import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffect;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.function.*;

public class ArmorEffectComponent<T>
		extends ArmorEffect
{
	protected final Supplier<? extends DataComponentType<T>> type;
	protected final Function<Boolean, @Nullable T> state;
	
	public ArmorEffectComponent(Supplier<? extends DataComponentType<T>> type, Function<Boolean, @Nullable T> state)
	{
		this.type = type;
		this.state = state;
	}
	
	@Override
	public void onEffectEnabled(Player player, ItemStack armorStack)
	{
		super.onEffectEnabled(player, armorStack);
		var res = state.apply(true);
		if(res == null) armorStack.remove(type);
		else armorStack.set(type, res);
	}
	
	@Override
	public void onEffectDisabled(Player player, ItemStack armorStack)
	{
		super.onEffectDisabled(player, armorStack);
		var res = state.apply(false);
		if(res == null) armorStack.remove(type);
		else armorStack.set(type, res);
	}
}