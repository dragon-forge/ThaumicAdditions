package dev.zeith.thaumadds.compat.hammerlib.block;

import dev.zeith.thaumadds.api.event.DetermineLightColorEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModLoader;
import org.jetbrains.annotations.Nullable;
import org.joml.SimplexNoise;
import org.zeith.hammerlib.api.lighting.ColoredLight;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

import java.util.*;

public class BlockLightContainer
		implements IGlowingBlock
{
	private static final List<BlockLightContainer> KNOWN_CONTAINERS = new ArrayList<>();
	
	protected final Block owner;
	private boolean initialized;
	private final Map<BlockState, LightInfo> lights = new IdentityHashMap<>();
	private static final LightInfo NO_LIGHT = new LightInfo(0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
	
	public BlockLightContainer(Block owner)
	{
		this.owner = owner;
		synchronized(KNOWN_CONTAINERS)
		{
			KNOWN_CONTAINERS.add(this);
		}
	}
	
	public static void resetAll()
	{
		KNOWN_CONTAINERS.forEach(BlockLightContainer::reset);
	}
	
	public void reset()
	{
		initialized = false;
	}
	
	private void initLight(Level level)
	{
		if(initialized) return;
		initialized = true;
		
		lights.clear();
		for(BlockState state : owner.getStateDefinition().getPossibleStates())
		{
			DetermineLightColorEvent event = ModLoader.postEventWithReturn(new DetermineLightColorEvent(level.registryAccess(), state));
			lights.put(state,
					new LightInfo(
							event.getRed(),
							event.getGreen(),
							event.getBlue(),
							event.getRadiusBase(),
							event.getRadiusFlicker()
					)
			);
		}
	}
	
	@Override
	public @Nullable ColoredLight produceColoredLight(Level level, int x, int y, int z, BlockState state, float partialTicks)
	{
		initLight(level);
		return lights.getOrDefault(state, NO_LIGHT).get(x, y, z, level.getGameTime(), partialTicks);
	}
	
	@Override
	public @Nullable ColoredLight produceColoredLight(Level level, BlockPos pos, BlockState state, float partialTicks)
	{
		initLight(level);
		return lights.getOrDefault(state, NO_LIGHT).get(pos.getX(), pos.getY(), pos.getZ(), level.getGameTime(), partialTicks);
	}
	
	private record LightInfo(float lightRed, float lightGreen, float lightBlue, float lightRadiusBase, float lightRadiusFlicker)
	{
		public ColoredLight get(int x, int y, int z, long time, float partialTicks)
		{
			if(this == NO_LIGHT)
				return null;
			
			// For static lights, no flickering is applied.
			float flicker = partialTicks != IGlowingBlock.STATIC_LIGHT_PARTIAL_TICK && lightRadiusFlicker > 0.1F
			                ? SimplexNoise.noise(80.0F * x + (float) ((time + (double) partialTicks) / 40.0), 160 * y * z)
			                : 0.0F;
			
			return new ColoredLight(x + 0.5F, y + 0.5F, z + 0.5F, lightRed, lightGreen, lightBlue, 1.0F, lightRadiusBase + lightRadiusFlicker * flicker);
		}
	}
}