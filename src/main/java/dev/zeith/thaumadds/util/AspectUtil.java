package dev.zeith.thaumadds.util;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.*;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.io.serializers.codec.*;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;
import org.zeith.hammerlib.util.colors.ColorHelper;
import org.zeith.hammerlib.util.java.Cast;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.*;
import java.util.function.*;

public class AspectUtil
{
	public static final int WILDCARD = Short.MAX_VALUE;
	
	public static final Comparator<Holder<IAspect>> ASPECT_COMPARATOR = AspectUtil::compareAspect;
	
	public static final Codec<AspectList> ASPECT_AS_MAP_CODEC = ExtraCodecs
			.strictUnboundedMap(RegistryFixedCodec.create(IAspect.REGISTRY_KEY), Codec.INT)
			.xmap(map ->
					{
						var aspects = AspectList.EMPTY;
						for(Map.Entry<Holder<IAspect>, Integer> e : map.entrySet())
							aspects = aspects.add(e.getKey(), e.getValue());
						return aspects;
					}, list ->
					{
						var es = list.entries();
						Map<Holder<IAspect>, Integer> map = new HashMap<>(es.size());
						for(var e : es) map.put(e.aspect(), e.amount());
						return Collections.unmodifiableMap(map);
					}
			);
	
	@CodecSerializer
	public static final ICodecSerializer<AspectList> ASPECT_LIST_CODEC_SERIALIZER = ICodecSerializer.of(AspectList.class, ASPECT_AS_MAP_CODEC, Cast.constant(AspectList.EMPTY));
	
	public static boolean same(Holder<IAspect> a, Holder<IAspect> b)
	{
		return a != null && b != null && a.isBound() && b.isBound() && a.value().tag().equals(b.value().tag());
	}
	
	public static AspectList transformCounts(AspectList list, IntUnaryOperator op)
	{
		AspectList result = AspectList.EMPTY;
		for(AspectInstance inst : list.entries())
		{
			int count = op.applyAsInt(inst.amount());
			if(count > 0) result = result.add(inst.withAmount(count));
		}
		return result;
	}
	
	public static int applyAspectEffects(LivingEntity entity, ItemStack foodStack, AspectList salt)
	{
		int maxSalt = foodStack.getOrDefault(DataComponentsTA.VIS_SALT_CAPACITY, ItemVisSalt.MAX_VIS);
		return AspectUtil.applyAspectEffects(AspectEffectContext.builder(), entity, salt, i -> maxSalt);
	}
	
	public static int applyAspectEffects(AspectEffectContext.AspectEffectContextBuilder builder, LivingEntity entity, AspectList aspects, ToIntFunction<AspectInstance> maxCount)
	{
		if(entity.level().isClientSide()) return 0;
		int appliedCount = 0;
		for(AspectInstance entry : aspects.entries())
		{
			IAspectEffect effect = entry.aspect().getData(DataMapsTA.ASPECT_EFFECTS);
			if(effect == null) continue;
			AspectEffectContext ctx = builder.amount(entry.amount()).maxAmount(maxCount.applyAsInt(entry)).build();
			if(effect.apply(entity, ctx)) ++appliedCount;
		}
		return appliedCount;
	}
	
	@Nullable
	public static AspectInstance getCrystalAspect(ItemStack stack, boolean cycleIfMissing)
	{
		AspectInstance instance = stack.get(TTDataComponents.CRYSTAL_ASPECT.get());
		if(instance == null && cycleIfMissing)
		{
			var regs = TagsUpdateListener.getRegistryAccess();
			var registry = regs.registry(IAspect.REGISTRY_KEY).orElse(null);
			if(registry != null)
			{
				int skip = Math.toIntExact(Math.abs(System.currentTimeMillis() / 1000L % registry.size()));
				var asp = registry.holders().skip(skip).findFirst().orElse(null);
				if(asp != null) instance = new AspectInstance(asp, 1);
			}
		}
		return instance;
	}
	
	public static AspectList removeWildcard(AspectList from, AspectList toRemove)
	{
		AspectList result = from;
		for(AspectInstance entry : toRemove.entries())
		{
			if(entry.amount() == WILDCARD)
				result = result.without(entry.aspect());
			else
				result = result.remove(entry.aspect(), entry.amount());
		}
		return result;
	}
	
	public static AspectList primals(HolderLookup.Provider lookup, int amount)
	{
		return AspectList.EMPTY
				.add(lookup.holderOrThrow(TTAspects.AER), amount)
				.add(lookup.holderOrThrow(TTAspects.AQUA), amount)
				.add(lookup.holderOrThrow(TTAspects.ORDO), amount)
				.add(lookup.holderOrThrow(TTAspects.PERDITIO), amount)
				.add(lookup.holderOrThrow(TTAspects.IGNIS), amount)
				.add(lookup.holderOrThrow(TTAspects.TERRA), amount);
	}
	
	/**
	 * Gets the average color of the entire aspect list. The color also depends
	 * on the quantity of aspects, if desired.
	 */
	public static int getColor(AspectList list)
	{
		if(list != null && !list.isEmpty())
		{
			var all = list.entries();
			int total = 0;
			float r = 0, g = 0, b = 0;
			for(var entry : all)
			{
				int count = entry.amount();
				total += count;
				int rgb = entry.aspect().value().color();
				r += ColorHelper.getRed(rgb) * count;
				g += ColorHelper.getGreen(rgb) * count;
				b += ColorHelper.getBlue(rgb) * count;
			}
			return ColorHelper.packARGB(1.0F, r / total, g / total, b / total);
		}
		
		return 0xFFFFFFFF;
	}
	
	public static void writeAspect(CompoundTag nbt, String key, @Nullable Holder<IAspect> aspect)
	{
		if(aspect == null || !aspect.isBound()) return;
		nbt.putString(key, aspect.getKey().location().toString());
	}
	
	public static @Nullable Holder<IAspect> readAspect(CompoundTag nbt, String key, HolderLookup.Provider provider)
	{
		if(!nbt.contains(key, Tag.TAG_STRING)) return null;
		var rl = Resources.locationOrNull(nbt.getString(key));
		if(rl == null) return null;
		return provider.holder(ResourceKey.create(IAspect.REGISTRY_KEY, rl)).orElse(null);
	}
	
	public static int compareAspects(List<Holder<IAspect>> a, List<Holder<IAspect>> b)
	{
		return compareAspect(bestAspectOption(a), bestAspectOption(b));
	}
	
	public static int compareAspect(Holder<IAspect> ha, Holder<IAspect> hb)
	{
		boolean pa = ha.value().isPrimal();
		boolean pb = hb.value().isPrimal();
		if(pa != pb) return pa ? -1 : 1;
		return ha.value().tag().compareTo(hb.value().tag());
	}
	
	private static Holder<IAspect> bestAspectOption(List<Holder<IAspect>> options)
	{
		Holder<IAspect> best = null;
		for(Holder<IAspect> h : options)
			if(best == null || (best.value().isPrimal() != h.value().isPrimal() ? h.value().isPrimal() : h.value().tag().compareTo(best.value().tag()) < 0))
				best = h;
		return best;
	}
}