package dev.zeith.thaumadds.api.aspect;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

import java.util.*;

public class RegisterAspectReplacersEvent
		extends Event
		implements IModBusEvent
{
	private final List<IAspectReplacer> replacers = new ArrayList<>();
	
	/**
	 * Registers a replacer to run after the built-ins.
	 *
	 * @param contributor
	 * 		the replacer to add
	 */
	public void register(IAspectReplacer contributor)
	{
		replacers.add(contributor);
	}
	
	/**
	 * Returns the replacers registered by this event, in registration order. Intended for the
	 * implementation that fires the event; addons register through {@link #register}.
	 *
	 * @return an unmodifiable view of the registered replacers
	 */
	public List<IAspectReplacer> replacers()
	{
		return List.copyOf(replacers);
	}
}