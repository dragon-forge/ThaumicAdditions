package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public interface ISealEntity
{
	int maxSymbols();
	
	Level getSealLevel();
	
	BlockPos getSealPos();
	
	Direction getSealDirection();
	
	default boolean isClientSide()
	{
		return getSealLevel().isClientSide();
	}
	
	Optional<Holder<IAspect>> getSymbol(int index);
	
	Optional<Holder<IAspect>> setSymbol(int index, @Nullable Holder<IAspect> symbol);
}