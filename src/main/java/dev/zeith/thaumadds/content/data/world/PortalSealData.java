package dev.zeith.thaumadds.content.data.world;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.utils.OrientedGlobalPos;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class PortalSealData
		extends SavedData
{
	public static final boolean LOGGING = InfoTA.modSystemProperty("logging.seals.portal");
	private static final ResourceLocation DEFAULT_KEY = InfoTA.id("__unbound");
	private static final String DATA_NAME = InfoTA.MOD_ID + "_portal_seals";
	private static final SavedData.Factory<PortalSealData> FACTORY = new SavedData.Factory<>(PortalSealData::new, PortalSealData::new, DataFixTypes.LEVEL);
	
	protected final Map<UUID, Map<ResourceLocation, Map<GlobalPos, Direction>>> portals = new HashMap<>();
	
	public PortalSealData()
	{
	}
	
	public PortalSealData(CompoundTag tag, HolderLookup.Provider registries)
	{
		this();
		
		AtomicInteger positions = new AtomicInteger();
		
		final var directions = Direction.values();
		var players = tag.getList("Players", Tag.TAG_COMPOUND);
		for(int i = 0, len = players.size(); i < len; i++)
		{
			var plTag = players.getCompound(i);
			var keyed = forPlayer(plTag.getUUID("Id"));
			
			var portals = plTag.getCompound("Portals");
			for(String key : portals.getAllKeys())
			{
				var aspectId = Resources.locationOrNull(key);
				var lst = portals.getList(key, Tag.TAG_COMPOUND);
				if(aspectId == null || lst.isEmpty()) continue;
				
				Map<GlobalPos, Direction> map = new LinkedHashMap<>(lst.size());
				for(int i1 = 0, len1 = lst.size(); i1 < len1; i1++)
				{
					var posTag = lst.getCompound(i1);
					var dimId = Resources.locationOrNull(posTag.getString("Dim"));
					if(dimId == null) continue;
					var gpos = new GlobalPos(
							ResourceKey.create(Registries.DIMENSION, dimId),
							BlockPos.of(posTag.getLong("XYZ"))
					);
					var dir = directions[posTag.getByte("Dir")];
					map.put(gpos, dir);
				}
				
				keyed.put(aspectId, map);
			}
		}
		
		log.info("Loaded {} portal seals from {} players.", positions, players.size());
	}
	
	public static PortalSealData get(ServerLevel level)
	{
		return get(level.getServer());
	}
	
	public static PortalSealData get(MinecraftServer server)
	{
		return server.overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
	}
	
	@UnmodifiableView
	public @NotNull Map<GlobalPos, Direction> getPortalsFor(UUID playerId, @Nullable Holder<IAspect> aspect)
	{
		var mm = portals.get(playerId);
		if(mm != null && !mm.isEmpty()) return Collections.unmodifiableMap(mm.get(fromAspect(aspect)));
		return Map.of();
	}
	
	public void invalidatePosition(GlobalPos pos)
	{
		boolean changed = false;
		for(var mm : portals.values())
			for(var keyed : mm.values())
				if(keyed.remove(pos) != null)
					changed = true;
		if(changed)
		{
			setDirty();
			if(LOGGING)
				log.info("Invalidated portal seal @ {}", pos);
		}
	}
	
	public boolean registerPortal(UUID playerId, @Nullable Holder<IAspect> aspect, OrientedGlobalPos pos)
	{
		final var mm = forPlayer(playerId);
		final var key = fromAspect(aspect);
		final var keyed = mm.computeIfAbsent(key, (s) -> new LinkedHashMap<>());
		if(keyed.put(pos.globalPos(), pos.dir()) != pos.dir())
		{
			setDirty();
			if(LOGGING)
				log.info("Registered portal seal @ {} on channel {}", pos, key);
			return true;
		}
		return false;
	}
	
	public boolean unregisterPortal(UUID playerId, @Nullable Holder<IAspect> aspect, OrientedGlobalPos pos)
	{
		final var mm = forPlayer(playerId);
		final var key = fromAspect(aspect);
		var reg = mm.get(key);
		if(reg != null && reg.remove(pos.globalPos(), pos.dir()))
		{
			setDirty();
			if(LOGGING)
				log.info("Unregistered portal seal @ {} on channel {}", pos, key);
			return true;
		}
		return false;
	}
	
	protected @NotNull ResourceLocation fromAspect(@Nullable Holder<IAspect> aspect)
	{
		ResourceKey<IAspect> key;
		return aspect == null || (key = aspect.getKey()) == null ? DEFAULT_KEY : key.location();
	}
	
	protected @NotNull Map<ResourceLocation, Map<GlobalPos, Direction>> forPlayer(UUID playerId)
	{
		return portals.computeIfAbsent(playerId, i -> new HashMap<>());
	}
	
	@Override
	public CompoundTag save(CompoundTag pTag, HolderLookup.Provider pRegistries)
	{
		var players = InstanceHelpers.newNBTList();
		
		for(var e0 : portals.entrySet())
		{
			boolean shouldSave = false;
			
			var portals = InstanceHelpers.newNBTCompound();
			for(var e1 : e0.getValue().entrySet())
			{
				var possTag = InstanceHelpers.newNBTList();
				
				var posCoords = e1.getValue();
				if(posCoords.isEmpty()) continue; // Skip maps with no positions
				else shouldSave = true;
				
				for(var gpos : posCoords.entrySet())
				{
					var posTag = InstanceHelpers.newNBTCompound();
					var gp = gpos.getKey();
					posTag.putString("Dim", gp.dimension().location().toString());
					posTag.putLong("XYZ", gp.pos().asLong());
					posTag.putByte("Dir", (byte) gpos.getValue().get3DDataValue());
					possTag.add(posTag);
				}
				
				portals.put(e1.getKey().toString(), possTag);
			}
			
			if(shouldSave)
			{
				var plTag = InstanceHelpers.newNBTCompound();
				plTag.putUUID("Id", e0.getKey());
				plTag.put("Portals", portals);
				players.add(plTag);
			}
		}
		
		pTag.put("Players", players);
		return pTag;
	}
}