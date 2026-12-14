package dev.zeith.thaumadds.init.block;

import dev.zeith.thaumadds.content.block.BlockVisCrop;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface HiddenBlocksTA
{
	@RegistryName("vis_crop")
	BlockVisCrop VIS_CROP = new BlockVisCrop(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.CROP));
}
