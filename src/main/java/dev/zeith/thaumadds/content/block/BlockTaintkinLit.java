package dev.zeith.thaumadds.content.block;

import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import lombok.experimental.Delegate;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

public class BlockTaintkinLit extends BlockTaintkinCarved implements IGlowingBlock
{
	@Delegate(types = IGlowingBlock.class)
	protected BlockLightContainer lightContainer = new BlockLightContainer(this);
	
	public BlockTaintkinLit(Properties properties)
	{
		super(properties);
	}
}