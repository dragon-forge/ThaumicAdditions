package dev.zeith.thaumadds.mixins.thaumaturge.tile;

import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(BlockEntitySmelter.class)
public interface BlockEntitySmelterAccessor
{
	@Invoker("ventAbsorbs")
	static boolean ta$pub$ventAbsorbs(ServerLevel server, BlockPos pos, Direction[] vents, RandomSource random) {throw new UnsupportedOperationException();}
	
	@Invoker("pollute")
	static void ta$pub$pollute(ServerLevel server, BlockPos pos, int points) {throw new UnsupportedOperationException();}
	
	@Invoker("serverTick")
	void ta$pub$serverTick(ServerLevel server, BlockPos pos, BlockState state);
	
	@Invoker("stackIn")
	ItemStack ta$pub$stackIn(int slot);
	
	@Invoker("sidesWith")
	Direction[] ta$pub$sidesWith(Direction facing, boolean aux);
	
	@Invoker("putStack")
	void ta$pub$putStack(int slot, ItemStack stack);
}
