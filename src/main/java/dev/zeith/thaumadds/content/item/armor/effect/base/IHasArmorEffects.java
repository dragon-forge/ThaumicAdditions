package dev.zeith.thaumadds.content.item.armor.effect.base;

import org.jetbrains.annotations.NotNull;

public interface IHasArmorEffects
{
	void gatherAllEffects(@NotNull ArmorEffectList.ArmorEffectListBuilder builder);
}