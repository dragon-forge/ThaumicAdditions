package dev.zeith.thaumadds.mixins.thaumaturge.block;

import com.leclowndu93150.thaumaturge.content.world.plant.*;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import lombok.experimental.Delegate;
import org.spongepowered.asm.mixin.*;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

@Mixin(MagicPlantBlock.class)
public abstract class MagicPlantBlockMixin
		extends AbstractTTPlant
		implements IGlowingBlock
{
	@Delegate(types = {IGlowingBlock.class})
	private final @Unique BlockLightContainer ta$light = new BlockLightContainer(this);
	
	protected MagicPlantBlockMixin(Properties properties)
	{
		super(properties);
	}
}