package dev.zeith.thaumadds.client.render.item;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.common.util.Lazy;

import java.util.function.Supplier;

public record ExtBEWLR(Lazy<BlockEntityWithoutLevelRenderer> renderer)
		implements IClientItemExtensions
{
	public ExtBEWLR(Supplier<BlockEntityWithoutLevelRenderer> factory)
	{
		this(Lazy.of(factory));
	}
	
	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer()
	{
		return renderer.get();
	}
}