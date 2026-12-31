package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.OrientedGlobalPos;
import dev.zeith.thaumadds.content.data.world.PortalSealData;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPortalConfigured;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.net.*;
import dev.zeith.thaumadds.util.AspectUtil;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.*;
import org.joml.*;
import org.zeith.hammerlib.api.io.*;
import org.zeith.hammerlib.net.Network;
import org.zeith.hammerlib.util.world.WorldSnapshot;

import java.lang.Math;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class SealInstPortal
		extends SealEffectInstance<SealEffectPortalConfigured>
		implements IClientTickingSealInstance, IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	@NBTSerializable
	public OrientedGlobalPos currentlyLinkedRemote;
	
	@NBTSerializable
	public int cooldown;
	
	protected Optional<Holder<IAspect>> prevChannel;
	protected List<OrientedGlobalPos> allPositions = List.of();
	public int prevHoleSize, holeSize, targetHoleSize;
	
	// Only available on client side when open, is null on server to save on memory.
	public WorldSnapshot remoteViewArea;
	
	public SealInstPortal(ISealEntity seal, SealEffectPortalConfigured config)
	{
		super(seal, config);
	}
	
	@Override
	public void populateDescription(SealRuntime runtime, SealDescriptionBuilder builder)
	{
		var h = getChannelAspectHolder();
		if(h != null) builder.addArg(AspectComponents.name(h));
	}
	
	public @Nullable IAspect getChannelAspect()
	{
		int idx = config.channelIndex();
		if(idx < 0 || idx >= seal.maxSymbols()) return null;
		return seal.getSymbol(idx).filter(Holder::isBound).map(Holder::value).orElse(null);
	}
	
	public @Nullable Holder<IAspect> getChannelAspectHolder()
	{
		int idx = config.channelIndex();
		if(idx < 0 || idx >= seal.maxSymbols()) return null;
		return seal.getSymbol(idx).filter(Holder::isBound).orElse(null);
	}
	
	public static float[] transformViewAngles(Direction in, Direction out, float xRot, float yRot)
	{
		Vec3 sourceNormal = new Vec3(in.getStepX(), in.getStepY(), in.getStepZ());
		Vec3 destinationNormal = new Vec3(-out.getStepX(), -out.getStepY(), -out.getStepZ());
		Vec3 worldUp = new Vec3(0, 1, 0);
		Vec3 sourceUp = worldUp.subtract(sourceNormal.scale(worldUp.dot(sourceNormal)));
		Vec3 destinationUp = worldUp.subtract(destinationNormal.scale(worldUp.dot(destinationNormal)));
		if(sourceUp.lengthSqr() < 1.0E-6) sourceUp = new Vec3(0, 0, 1);
		if(destinationUp.lengthSqr() < 1.0E-6) destinationUp = new Vec3(0, 0, 1);
		sourceUp = sourceUp.normalize();
		destinationUp = destinationUp.normalize();
		Vec3 sourceRight = sourceUp.cross(sourceNormal).normalize();
		Vec3 destinationRight = destinationUp.cross(destinationNormal).normalize();
		
		float pitch = Mth.DEG_TO_RAD * xRot;
		float yaw = Mth.DEG_TO_RAD * yRot;
		Vec3 look = new Vec3(-Mth.sin(yaw) * Mth.cos(pitch), -Mth.sin(pitch), Mth.cos(yaw) * Mth.cos(pitch));
		
		Vec3 transformed = destinationRight.scale(look.dot(sourceRight)).add(destinationUp.scale(look.dot(sourceUp))).add(destinationNormal.scale(look.dot(sourceNormal))).normalize();
		
		return new float[] {
				(float) -Math.toDegrees(Math.asin(Mth.clamp(transformed.y, -1.0, 1.0))),
				(float) Math.toDegrees(Math.atan2(-transformed.x, transformed.z))
		};
	}
	
	@Override
	public void entityInside(Entity entity)
	{
		if(cooldown > 0 || seal.inSubLevel())
			return;
		var owner = seal.getOwner();
		if(owner == null)
			return;
		var rem = currentlyLinkedRemote;
		if(rem == null || !checkCondition()) return;
		if(entity.getType().is(TagsTA.EntityTypes.PORTAL_SEAL_BLOCKLIST))
			return;
		var world = seal.getSealLevel();
		if(!(world instanceof ServerLevel sl))
			return;
		var pos = seal.getSealPos();
		var sealShape = world.getBlockState(pos).getShape(world, pos);
		if(sealShape.isEmpty() || !sealShape.bounds().move(pos).inflate(1.0 / 8.0).intersects(entity.getBoundingBox()))
			return;
		
		var server = sl.getServer();
		
		var pLevel = server.getLevel(rem.dimension());
		if(pLevel == null) return;
		if(!(pLevel.getBlockEntity(rem.pos()) instanceof ISealEntity remoteSeal))
		{
			invalidateRemoteAndPickFirstAvailableTarget(server, owner, rem.globalPos());
			return;
		}
		var sr = remoteSeal.getRuntime();
		SealInstPortal remotePortal = sr != null ? sr.getInstance(SealEffectsTA.PORTAL, SealInstPortal.class) : null;
		if(remotePortal == null)
		{
			invalidateRemoteAndPickFirstAvailableTarget(server, owner, rem.globalPos());
			return;
		}
		
		var remoteDir = remoteSeal.getSealDirection();
		
		
		var boundary = seal.getSealBB();
		var center = boundary.getCenter();
		
		var localTransforms = new Matrix4d()
				.translate(center.x, center.y, center.z)
				.rotate(seal.getSealDirection().getOpposite().getRotation());
		var remoteTransforms = remoteSeal.getLocalTransform();
		Vector3d out = remoteTransforms.transformPosition(
				localTransforms
						.invert(new Matrix4d())
						.transformPosition(new Vector3d(entity.getX(), entity.getY(), entity.getZ()))
						.add(new Vector3d(0, entity.getBbWidth() * 2.0, 0))
		);
		Vec3 placePos = new Vec3(out.x, out.y, out.z);
		
		float[] outAngles = transformViewAngles(seal.getSealDirection(), remoteDir, entity.getXRot(), entity.getYRot());
		
		server.execute(() ->
		{
			Vec3 newVel = S2CPacketTeleportTransformingVelocity.transformVelocity(entity.getDeltaMovement(), new Matrix4f(localTransforms), new Matrix4f(remoteTransforms));
			
			if(entity instanceof ServerPlayer sp)
			{
				double pX = placePos.x, pY = placePos.y, pZ = placePos.z;
				float pYRot = outAngles[1], pXRot = outAngles[0];
				ChunkPos chunkpos = new ChunkPos(BlockPos.containing(pX, pY, pZ));
				pLevel.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, chunkpos, 1, sp.getId());
				sp.stopRiding();
				if(sp.isSleeping()) sp.stopSleepInBed(true, true);
				if(pLevel == sp.level())
				{
					// Replace sp.connection.teleport with our packet that also handles velocity transforms
					sp.connection.awaitingPositionFromClient = new Vec3(pX, pY, pZ);
					if(++sp.connection.awaitingTeleport == Integer.MAX_VALUE) sp.connection.awaitingTeleport = 0;
					sp.connection.awaitingTeleportTime = sp.connection.tickCount;
					sp.absMoveTo(pX, pY, pZ, pYRot, pXRot);
					var pkt = new ClientboundPlayerPositionPacket(pX, pY, pZ, pYRot, pXRot, Set.of(), sp.connection.awaitingTeleport);
					Network.sendTo(sp, new S2CPacketTeleportTransformingVelocity(new Matrix4f(localTransforms), new Matrix4f(remoteTransforms), pkt));
					sp.setDeltaMovement(newVel);
				} else
				{
					sp.setCamera(sp);
					sp.changeDimension(new DimensionTransition(pLevel, new Vec3(pX, pY, pZ), newVel, pYRot, pXRot, DimensionTransition.DO_NOTHING));
				}
				
				Network.sendTo(sp, new S2CPacketUISound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F));
				
				var targetBP = BlockPos.containing(placePos);
				long chunkPos = ChunkPos.asLong(targetBP);
				for(int x = -1; x <= 1; x++)
					for(int z = -1; z <= 1; z++)
					{
						int cx = ChunkPos.getX(chunkPos) + x;
						int cz = ChunkPos.getZ(chunkPos) + z;
						LevelChunk pChunk = pLevel.getChunk(cx, cz);
						Packet<?> packet = pChunk.getAuxLightManager(pChunk.getPos()).sendLightDataTo(new ClientboundLevelChunkWithLightPacket(pChunk, pLevel.getLightEngine(), null, null));
						sp.connection.send(packet);
					}
			} else
			{
				entity.teleportTo(pLevel, placePos.x, placePos.y, placePos.z, Set.of(), outAngles[1], outAngles[0]);
				entity.setDeltaMovement(newVel);
			}
		});
		
		if(entity instanceof Player pl)
		{
			pLevel.playSound(pl, seal.getSealPos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
			pLevel.playSound(pl, remoteSeal.getSealPos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 1.0F, 1.0F);
			remotePortal.cooldown = remotePortal.config.cooldown();
			remoteSeal.sealChanged(false);
			cooldown = 2;
			seal.sealChanged(false);
		} else
		{
			seal.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
			remoteSeal.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
			remotePortal.cooldown = remotePortal.config.cooldown() / 2;
			cooldown = 2;
			seal.sealChanged(false);
		}
		onWork.get();
	}
	
	public void invalidateRemoteAndPickFirstAvailableTarget(MinecraftServer server, UUID owner, GlobalPos rem)
	{
		PortalSealData.get(server, owner).invalidatePosition(rem);
		refreshAvailablePositions(server, owner);
		cyclePortal(server, owner);
	}
	
	@Override
	public void updateClient(Level level)
	{
		prevHoleSize = holeSize;
		if(holeSize != targetHoleSize)
			holeSize = targetHoleSize > holeSize ? holeSize + 1 : holeSize - 1;
		if(holeSize == 0 && prevHoleSize > 0)
		{
			seal.playSound(SoundsTA.PORTAL_CLOSE, 0.5F, 1.0F);
			remoteViewArea = null; // Make the world snapshot weakly reachable and let GC reclaim memory.
		} else if(prevHoleSize == 0 && holeSize > 0)
			seal.playSound(SoundsTA.PORTAL_OPEN, 0.5F, 1.0F);
	}
	
	public float getHoleSize(float partialTicks)
	{
		return Mth.lerp(partialTicks, prevHoleSize, holeSize);
	}
	
	public void syncTerrainToClients(MinecraftServer server, WorldSnapshot snapshot)
	{
		Network.sendToTracking(seal.getSealChunk(), new S2CPacketSyncPortalTerrain(seal.getSealPos(), snapshot));
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(cooldown > 0)
		{
			--cooldown;
			seal.sealChanged(false);
		}
		int ticks = seal.tickCount();
		if(ticks % 2 == 0)
		{
			int pths = targetHoleSize;
			var owner = seal.getOwner();
			
			targetHoleSize = owner != null && shouldBeOpen() ? 5 : 0;
			if(pths != targetHoleSize)
			{
				seal.sealChanged(true);
				if(targetHoleSize > 0)
					gatherRemoteSnapshot(level.getServer(), owner).thenAccept(ws -> syncTerrainToClients(level.getServer(), ws));
			}
		}
		if(ticks % 20 != 0 && cursor.volume > 0) return;
		
		var owner = seal.getOwner();
		if(owner != null)
		{
			int index = config.channelIndex();
			Optional<Holder<IAspect>> channel = index < 0 ? Optional.empty() : seal.getSymbol(config.channelIndex());
			PortalSealData psd = PortalSealData.get(level, owner);
			
			final var gpos = seal.getOrientedGlobalPos();
			if(!Objects.equals(prevChannel, channel))
			{
				psd.invalidatePosition(gpos.globalPos());
				if(!seal.inSubLevel()) psd.registerPortal(channel.orElse(null), gpos);
				prevChannel = channel;
			}
			
			refreshAvailablePositions(level.getServer(), owner);
		}
	}
	
	public void refreshAvailablePositions(MinecraftServer server, UUID owner)
	{
		PortalSealData psd = PortalSealData.get(server, owner);
		int index = config.channelIndex();
		Optional<Holder<IAspect>> channel = index < 0 ? Optional.empty() : seal.getSymbol(config.channelIndex());
		
		final var gpos = seal.getGlobalPos();
		
		Map<GlobalPos, Direction> positions = psd.getPortalsFor(channel.orElse(null));
		allPositions = positions.entrySet().stream().filter(g -> !gpos.equals(g.getKey())).map(OrientedGlobalPos::ofEntry).toList();
		
		boolean linkedRemoteChanged = false;
		if(currentlyLinkedRemote != null && currentlyLinkedRemote.globalPos() != null && !positions.containsKey(currentlyLinkedRemote.globalPos()))
		{
			currentlyLinkedRemote = null;
			linkedRemoteChanged = true;
		}
		if(currentlyLinkedRemote == null && !allPositions.isEmpty())
		{
			currentlyLinkedRemote = allPositions.getFirst();
			linkedRemoteChanged = true;
		}
		if(linkedRemoteChanged)
			seal.sealChanged(true);
	}
	
	public boolean shouldBeOpen()
	{
		if(cooldown > 0 || seal.inSubLevel() || !checkCondition())
			return false;
		var face = seal.getSealDirection();
		float spreadNegX = face.getAxis() != Axis.X ? 1 : face == Direction.WEST ? 1.0F : 0;
		float spreadNegY = face.getAxis() != Axis.Y ? 1 : face == Direction.DOWN ? 1.0F : 0;
		float spreadNegZ = face.getAxis() != Axis.Z ? 1 : face == Direction.NORTH ? 1.0F : 0;
		float spreadPosX = face.getAxis() != Axis.X ? 1 : face == Direction.EAST ? 1.0F : 0;
		float spreadPosY = face.getAxis() != Axis.Y ? 1 : face == Direction.UP ? 1.0F : 0;
		float spreadPosZ = face.getAxis() != Axis.Z ? 1 : face == Direction.SOUTH ? 1.0F : 0;
		var pos = seal.getSealPos();
		var viewArea = new AABB(pos.getX() - spreadNegX, pos.getY() - spreadNegY, pos.getZ() - spreadNegZ, pos.getX() + spreadPosX + 1, pos.getY() + spreadPosY + 1, pos.getZ() + spreadPosZ + 1);
		return !seal.getSealLevel().getEntitiesOfClass(Entity.class, viewArea, e -> !e.getType().is(TagsTA.EntityTypes.PORTAL_SEAL_BLOCKLIST)
				&& !e.isSpectator()
		).isEmpty()
				&& currentlyLinkedRemote != null;
	}
	
	@Override
	protected boolean onSealActivated(Player pPlayer, BlockHitResult pHitResult, InteractionHand hand, ItemStack maybeItem)
	{
		if(pPlayer.level() instanceof ServerLevel sl)
		{
			var o = seal.getOwner();
			if(o != null)
				cyclePortal(sl.getServer(), o);
		}
		pPlayer.playSound(SoundsTA.PORTAL_CLOSE, 1.0F, 1.0F);
		return true;
	}
	
	public void cyclePortal(@NotNull MinecraftServer server, UUID owner)
	{
		if(allPositions.isEmpty())
		{
			if(currentlyLinkedRemote != null)
				setCurrentlyLinkedRemote(server, null, owner);
			return;
		}
		
		int index;
		if(currentlyLinkedRemote == null || (index = allPositions.indexOf(currentlyLinkedRemote)) < 0)
		{
			setCurrentlyLinkedRemote(server, allPositions.getFirst(), owner);
			seal.sealChanged(true);
			return;
		}
		
		setCurrentlyLinkedRemote(server, allPositions.get((index + 1) % allPositions.size()), owner);
		seal.sealChanged(true);
	}
	
	public void setCurrentlyLinkedRemote(@NotNull MinecraftServer server, OrientedGlobalPos currentlyLinkedRemote, UUID owner)
	{
		this.currentlyLinkedRemote = currentlyLinkedRemote;
		seal.sealChanged(true);
		gatherRemoteSnapshot(server, owner).thenAccept(ws -> syncTerrainToClients(server, ws));
	}
	
	protected CompletableFuture<WorldSnapshot> gatherRemoteSnapshot(@NotNull MinecraftServer server, UUID owner)
	{
		WorldSnapshot area = new WorldSnapshot();
		var rem = currentlyLinkedRemote;
		if(rem == null) return CompletableFuture.completedFuture(area);
		if(!rem.valid())
		{
			currentlyLinkedRemote = null;
			refreshAvailablePositions(server, owner);
			cyclePortal(server, owner);
			return CompletableFuture.completedFuture(area);
		}
		var level = server.getLevel(rem.dimension());
		if(level == null) return CompletableFuture.completedFuture(area);
		
		if(!(level.getBlockEntity(rem.pos()) instanceof ISealEntity seal))
		{
			PortalSealData.get(server, owner).invalidatePosition(rem.globalPos());
			refreshAvailablePositions(server, owner);
			cyclePortal(server, owner);
			return CompletableFuture.completedFuture(area);
		}
		var sr = seal.getRuntime();
		SealInstPortal remotePortal = sr != null ? sr.getInstance(SealEffectsTA.PORTAL, SealInstPortal.class) : null;
		if(remotePortal == null)
		{
			PortalSealData.get(server, owner).invalidatePosition(rem.globalPos());
			refreshAvailablePositions(server, owner);
			cyclePortal(server, owner);
			return CompletableFuture.completedFuture(area);
		}
		remotePortal.defineWorkingArea();
		remotePortal.captureMyArea(area, true);
		return CompletableFuture.completedFuture(area);
	}
	
	protected void captureMyArea(WorldSnapshot target, boolean fullCapture)
	{
		if(!fullCapture && target.isEmpty()) fullCapture = true;
		if(fullCapture)
		{
			target.clear();
			cursor.resetCursor();
		}
		var myPos = seal.getSealPos();
		var level = seal.getSealLevel();
		do
		{
			var pos = cursor.next();
			if(myPos.equals(pos))
				continue;
			target.capture(level, pos);
		} while(cursor.index > 0);
	}
	
	@Override
	public void dispose()
	{
		super.dispose();
		if(seal.getSealLevel() instanceof ServerLevel sl && seal.getOwner() != null)
			PortalSealData
					.get(sl, seal.getOwner())
					.invalidatePosition(seal.getGlobalPos());
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = super.serializeNBT(provider);
		if(prevChannel != null)
		{
			if(prevChannel.isPresent())
				AspectUtil.writeAspect(nbt, "PrevChannel", prevChannel.orElse(null));
			else
				nbt.putBoolean("NoPrevChannel", true);
		}
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		super.deserializeNBT(provider, nbt);
		if(nbt.contains("PrevChannel"))
			prevChannel = Optional.ofNullable(AspectUtil.readAspect(nbt, "PrevChannel", provider));
		else
			prevChannel = nbt.getBoolean("NoPrevChannel") ? Optional.empty() : null;
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.viewDistance();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -radius, radius);
	}
	
	@Override
	public CompoundTag writeSyncData(HolderLookup.Provider provider)
	{
		var tag = new CompoundTag();
		NBTSerializationHelper.serializeField(provider, OrientedGlobalPos.class, currentlyLinkedRemote, tag, "Remote");
		tag.putInt("TargetHoleSize", targetHoleSize);
		return tag;
	}
	
	@Override
	public void readSyncData(HolderLookup.Provider provider, CompoundTag nbt)
	{
		if(nbt.contains("Remote")) currentlyLinkedRemote = (OrientedGlobalPos) NBTSerializationHelper.deserializeField(provider, OrientedGlobalPos.class, nbt, "Remote");
		else currentlyLinkedRemote = null;
		targetHoleSize = nbt.getInt("TargetHoleSize");
	}
}