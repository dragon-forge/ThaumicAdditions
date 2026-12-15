package dev.zeith.thaumadds.content.data.world;

import com.google.common.collect.*;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;

public class PortalSealData
		extends SavedData
{
	private static final ResourceLocation DEFAULT_KEY = InfoTA.id("__unbound");
	private static final String DATA_NAME = InfoTA.MOD_ID + "_portal_seals";
	private static final SavedData.Factory<PortalSealData> FACTORY = new SavedData.Factory<>(PortalSealData::new, PortalSealData::new, DataFixTypes.LEVEL);
	
	protected final Map<UUID, SetMultimap<ResourceLocation, GlobalPos>> portals = new HashMap<>();
	
	public PortalSealData()
	{
	}
	
	public PortalSealData(CompoundTag tag, HolderLookup.Provider registries)
	{
		this();
		
		var players = tag.getList("Players", Tag.TAG_COMPOUND);
		for(int i = 0, len = players.size(); i < len; i++)
		{
			var plTag = players.getCompound(i);
			var multimap = forPlayer(plTag.getUUID("Id"));
			
			var portals = plTag.getCompound("Portals");
			for(String key : portals.getAllKeys())
			{
				var aspectId = Resources.locationOrNull(key);
				var lst = portals.getList(key, Tag.TAG_COMPOUND);
				if(aspectId == null || lst.isEmpty()) continue;
				
				multimap.putAll(aspectId, new Iterable<>()
						{
							@Override
							public @NotNull Iterator<GlobalPos> iterator()
							{
								return lst
										.stream()
										.map(CompoundTag.class::cast)
										.map(posTag ->
										{
											var dimId = Resources.locationOrNull(posTag.getString("Dim"));
											if(dimId == null) return null;
											return new GlobalPos(
													ResourceKey.create(Registries.DIMENSION, dimId),
													BlockPos.of(posTag.getLong("XYZ"))
											);
										})
										.filter(Objects::nonNull)
										.iterator();
							}
						}
				);
			}
		}
	}
	
	public static PortalSealData get(ServerLevel level)
	{
		return level.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, DATA_NAME);
	}
	
	@UnmodifiableView
	public @NotNull Set<GlobalPos> getPortalsFor(UUID playerId, @Nullable Holder<IAspect> aspect)
	{
		var mm = portals.get(playerId);
		if(mm != null && !mm.isEmpty()) return Collections.unmodifiableSet(mm.get(fromAspect(aspect)));
		return Set.of();
	}
	
	public boolean registerPortal(UUID playerId, @Nullable Holder<IAspect> aspect, GlobalPos globalPos)
	{
		var mm = forPlayer(playerId);
		if(mm.put(fromAspect(aspect), globalPos))
		{
			setDirty();
			return true;
		}
		return false;
	}
	
	public boolean unregisterPortal(UUID playerId, @Nullable Holder<IAspect> aspect, GlobalPos globalPos)
	{
		var mm = forPlayer(playerId);
		if(mm.remove(fromAspect(aspect), globalPos))
		{
			setDirty();
			return true;
		}
		return false;
	}
	
	protected @NotNull ResourceLocation fromAspect(@Nullable Holder<IAspect> aspect)
	{
		ResourceKey<IAspect> key;
		return aspect == null || (key = aspect.getKey()) == null ? DEFAULT_KEY : key.location();
	}
	
	protected @NotNull SetMultimap<ResourceLocation, GlobalPos> forPlayer(UUID playerId)
	{
		return portals.computeIfAbsent(playerId, i -> MultimapBuilder.hashKeys().linkedHashSetValues().build());
	}
	
	@Override
	public CompoundTag save(CompoundTag pTag, HolderLookup.Provider pRegistries)
	{
		var players = InstanceHelpers.newNBTList();
		
		for(var e0 : portals.entrySet())
		{
			boolean shouldSave = false;
			
			var portals = InstanceHelpers.newNBTCompound();
			for(var e1 : e0.getValue().asMap().entrySet())
			{
				var possTag = InstanceHelpers.newNBTList();
				
				var posCoords = e1.getValue();
				if(posCoords.isEmpty()) continue; // Skip maps with no positions
				else shouldSave = true;
				
				for(var gpos : posCoords)
				{
					var posTag = InstanceHelpers.newNBTCompound();
					posTag.putString("Dim", gpos.dimension().location().toString());
					posTag.putLong("XYZ", gpos.pos().asLong());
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