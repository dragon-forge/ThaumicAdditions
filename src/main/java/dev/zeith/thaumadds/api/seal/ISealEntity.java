package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.utils.OrientedGlobalPos;
import dev.zeith.thaumadds.util.QuerySerializable;
import net.minecraft.core.*;
import net.minecraft.network.chat.*;
import net.minecraft.sounds.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.*;
import org.joml.Matrix4d;
import org.zeith.hammerlib.HammerLib;
import org.zeith.hammerlib.util.mcf.LogicalSidePredictor;

import java.util.*;
import java.util.function.*;

public interface ISealEntity
{
	boolean inSubLevel();
	
	@NotNull
	QuerySerializable getSealQuery();
	
	int tickCount();
	
	@Nullable
	SealRuntime getRuntime();
	
	@Nullable
	UUID getOwner();
	
	int maxSymbols();
	
	Level getSealLevel();
	
	BlockPos getSealPos();
	
	boolean isWorking();
	
	default AABB getSealBB()
	{
		var lvl = getSealLevel();
		var pos = getSealPos();
		var sh = lvl.getBlockState(pos).getShape(lvl, pos);
		if(!sh.isEmpty()) return sh.bounds().move(pos);
		return new AABB(pos);
	}
	
	Direction getSealDirection();
	
	@Range(from = 0, to = 15)
	int getEmittedRedstoneSignal();
	
	void setEmittedRedstoneSignal(@Range(from = 0, to = 15) int strength);
	
	default @NotNull MutableComponent getDescription()
	{
		var rt = getRuntime();
		if(rt != null) return rt.getSealDescription();
		return Component.translatable(InfoTA.id("none").toLanguageKey("seal_combination"));
	}
	
	default GlobalPos getGlobalPos()
	{
		return GlobalPos.of(getSealLevel().dimension(), getSealPos());
	}
	
	default OrientedGlobalPos getOrientedGlobalPos()
	{
		return new OrientedGlobalPos(getSealDirection(), getGlobalPos());
	}
	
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
	
	default <T> T withRuntime(Function<SealRuntime, T> handler, T defaultValue)
	{
		var r = getRuntime();
		if(r != null) return handler.apply(r);
		return defaultValue;
	}
	
	default Vec3i getSealNormal()
	{
		return getSealDirection().getNormal();
	}
	
	default Vec3 getSealNormald()
	{
		return Vec3.atLowerCornerOf(getSealDirection().getNormal());
	}
	
	default Matrix4d getLocalTransform()
	{
		var boundary = getSealBB();
		var center = boundary.getCenter();
		return new Matrix4d()
				.translate(center.x, center.y, center.z)
				.rotate(getSealDirection().getRotation());
	}
	
	void sealChanged(boolean syncToClients);
	
	default boolean isClientSide()
	{
		var level = getSealLevel();
		return level != null ? level.isClientSide() : LogicalSidePredictor.getCurrentLogicalSide().isClient();
	}
	
	Optional<Holder<IAspect>> getSymbol(int index);
	
	Optional<Holder<IAspect>> setSymbol(int index, @Nullable Holder<IAspect> symbol);
	
	default void playSound(SoundEvent sound)
	{
		playSound(sound, 1.0F, 1.0F);
	}
	
	default void playSound(SoundEvent sound, float volume, float pitch)
	{
		playSound(sound, SoundSource.BLOCKS, volume, pitch);
	}
	
	default void playSound(SoundEvent sound, SoundSource source, float volume, float pitch)
	{
		var lv = getSealLevel();
		lv.playSound(lv.isClientSide() ? HammerLib.PROXY.getClientPlayer() : null, getSealPos(), sound, source, volume, pitch);
	}
	
	default LevelChunk getSealChunk()
	{
		return getSealLevel().getChunkAt(getSealPos());
	}
}