package dev.zeith.thaumadds.api.event;

import lombok.Getter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.vibrations.*;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@Getter
public class VibrationEvent
		extends LevelEvent
		implements ICancellableEvent
{
	private final VibrationSystem.Data data;
	private final VibrationSystem.User user;
	private final VibrationInfo info;
	
	public VibrationEvent(ServerLevel level, VibrationSystem.Data data, VibrationSystem.User user, VibrationInfo info)
	{
		super(level);
		this.data = data;
		this.user = user;
		this.info = info;
	}
	
	@Override
	public ServerLevel getLevel()
	{
		return (ServerLevel) super.getLevel();
	}
}