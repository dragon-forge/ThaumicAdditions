package dev.zeith.thaumadds.content.data;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.utils.*;
import net.minecraft.core.registries.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;

import java.util.List;
import java.util.function.Predicate;

public record EntityFilter(boolean items, boolean monsters, boolean animals, boolean living, List<TagOrEntry<EntityType<?>>> selector)
		implements Predicate<Entity>
{
	public static final MapCodec<EntityFilter> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.BOOL.optionalFieldOf("items", false).forGetter(EntityFilter::items),
					Codec.BOOL.optionalFieldOf("monsters", false).forGetter(EntityFilter::monsters),
					Codec.BOOL.optionalFieldOf("animals", false).forGetter(EntityFilter::animals),
					Codec.BOOL.optionalFieldOf("living", false).forGetter(EntityFilter::living),
					ThaumicCodecs.oneOrMultiple(TagOrEntry.codec(Registries.ENTITY_TYPE), true).optionalFieldOf("selector", List.of()).forGetter(EntityFilter::selector)
			).apply(inst, EntityFilter::new)
	);
	
	@Override
	public boolean test(Entity entity)
	{
		if(!selector.isEmpty())
		{
			var holder = BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType());
			for(TagOrEntry<EntityType<?>> test : selector)
				if(test.test(holder))
					return true;
		}
		return (items() && entity instanceof ItemEntity)
				|| (monsters() && entity instanceof Monster)
				|| (animals() && entity instanceof Animal)
				|| (living() && entity instanceof LivingEntity);
	}
}