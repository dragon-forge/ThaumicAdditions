package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

public interface ISealEntity
{
	int tickCount();
	
	@Nullable
	SealRuntime getRuntime();
	
	int maxSymbols();
	
	Level getSealLevel();
	
	BlockPos getSealPos();
	
	Direction getSealDirection();
	
	default boolean isReceivingRedstone()
	{
		return getRedstoneSignal() > 0;
	}
	
	default int getRedstoneSignal()
	{
		return getSealLevel().getBestNeighborSignal(getSealPos());
	}
	
	default void withRuntime(Consumer<SealRuntime> handler)
	{
		var r = getRuntime();
		if(r != null) handler.accept(r);
	}
	
	default Vec3i getSealNormal()
	{
		return getSealDirection().getNormal();
	}
	
	default Vec3 getSealNormald()
	{
		return Vec3.atLowerCornerOf(getSealDirection().getNormal());
	}
	
	void sealChanged(boolean syncToClients);
	
	default boolean isClientSide()
	{
		return getSealLevel().isClientSide();
	}
	
	Optional<Holder<IAspect>> getSymbol(int index);
	
	Optional<Holder<IAspect>> setSymbol(int index, @Nullable Holder<IAspect> symbol);
}