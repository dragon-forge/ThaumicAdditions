package dev.zeith.thaumadds.api.data;

import com.leclowndu93150.thaumaturge.content.device.mirror.*;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.jetbrains.annotations.*;

/**
 * Register for custom {@link BlockEntityMirror} classes to let ThaumicAdditions know your tile is a mirror (optionally) linked to another mirror.
 */
public record MirrorData(@NotNull GlobalPos mirrorPos, boolean isLinked, @Nullable GlobalPos linkPos)
{
	public static final BlockCapability<MirrorData, Void> CAPABILITY = BlockCapability.create(InfoTA.id("mirror_provider"), MirrorData.class, Void.class);
	
	@Nullable
	public static MirrorData get(Level world, BlockPos pos)
	{
		var cap = world.getCapability(CAPABILITY, pos);
		if(cap != null) return cap;
		
		if(world.getBlockEntity(pos) instanceof BlockEntityMirrorBase base)
			return new MirrorData(GlobalPos.of(world.dimension(), pos), base.linked, base.link);
		
		return null;
	}
}