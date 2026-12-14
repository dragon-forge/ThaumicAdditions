package dev.zeith.thaumadds.api.item;

import net.minecraft.core.component.DataComponentPatch;

public interface IComponentPatcherItem
{
	void patchComponents(DataComponentPatch.Builder builder);
}