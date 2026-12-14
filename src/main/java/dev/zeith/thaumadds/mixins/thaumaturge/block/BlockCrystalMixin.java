package dev.zeith.thaumadds.mixins.thaumaturge.block;

import com.leclowndu93150.thaumaturge.content.world.crystal.BlockCrystal;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import lombok.experimental.Delegate;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.*;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

@Mixin(BlockCrystal.class)
public abstract class BlockCrystalMixin
		extends Block
		implements IGlowingBlock
{
	@Delegate(types = {IGlowingBlock.class})
	private final @Unique BlockLightContainer ta$light = new BlockLightContainer(this);
	
	protected BlockCrystalMixin(Properties properties)
	{
		super(properties);
	}
}