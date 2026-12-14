package dev.zeith.thaumadds.mixins.thaumaturge.block;

import com.leclowndu93150.thaumaturge.content.misc.nitor.BlockNitor;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import lombok.experimental.Delegate;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.*;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

@Mixin(BlockNitor.class)
public abstract class BlockNitorMixin
		extends Block
		implements IGlowingBlock
{
	@Delegate(types = {IGlowingBlock.class})
	private final @Unique BlockLightContainer ta$light = new BlockLightContainer(this);
	
	public BlockNitorMixin(Properties p_49795_)
	{
		super(p_49795_);
	}
}