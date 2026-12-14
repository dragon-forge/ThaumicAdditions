package dev.zeith.thaumadds.api.event;

import lombok.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

@Getter
@Setter
@RequiredArgsConstructor
public class DetermineLightColorEvent
		extends Event
		implements IModBusEvent
{
	protected final RegistryAccess registries;
	protected final BlockState blockState;
	protected float red;
	protected float green;
	protected float blue;
	protected float radiusBase;
	protected float radiusFlicker;
}