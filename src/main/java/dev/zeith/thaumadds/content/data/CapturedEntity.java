package dev.zeith.thaumadds.content.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.*;
import net.minecraft.network.codec.*;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.io.serializers.codec.CodecSerializer;

public record CapturedEntity(
		Holder<EntityType<?>> type,
		Component name,
		double health, double maxHealth,
		CompoundTag data
)
{
	@CodecSerializer(CapturedEntity.class)
	public static final Codec<CapturedEntity> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(
					RegistryFixedCodec.create(Registries.ENTITY_TYPE).fieldOf("type").forGetter(CapturedEntity::type),
					ComponentSerialization.CODEC.fieldOf("name").forGetter(CapturedEntity::name),
					Codec.DOUBLE.fieldOf("health").forGetter(CapturedEntity::health),
					Codec.DOUBLE.fieldOf("max_health").forGetter(CapturedEntity::maxHealth),
					CompoundTag.CODEC.fieldOf("data").forGetter(CapturedEntity::data)
			).apply(instance, CapturedEntity::new)
	);
	
	public static final StreamCodec<RegistryFriendlyByteBuf, CapturedEntity> STREAM_CODEC_WITHOUT_DATA = StreamCodec.composite(
			ByteBufCodecs.idMapper(BuiltInRegistries.ENTITY_TYPE.asHolderIdMap()), CapturedEntity::type,
			ComponentSerialization.STREAM_CODEC, CapturedEntity::name,
			ByteBufCodecs.DOUBLE, CapturedEntity::health,
			ByteBufCodecs.DOUBLE, CapturedEntity::maxHealth,
			CapturedEntity::of
	);
	
	@Nullable
	public Entity create(Level level, boolean duplicate)
	{
		if(!type.isBound()) return null;
		Entity e = type.value().create(level);
		if(e == null) return null;
		var dataCopy = data.copy();
		if(duplicate) dataCopy.remove("UUID");
		e.load(dataCopy);
		return e;
	}
	
	public static CapturedEntity of(Holder<EntityType<?>> type, Component name, double health, double maxHealth)
	{
		return new CapturedEntity(type, name, health, maxHealth, new CompoundTag());
	}
	
	public static CapturedEntity of(LivingEntity entity)
	{
		var data = entity.saveWithoutId(new CompoundTag());
		data.remove("Pos"); //
		data.remove("Motion"); //
		data.remove("Rotation"); //
		data.remove("FallDistance"); //
		return new CapturedEntity(
				BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()),
				entity.getName(),
				entity.getHealth(),
				entity.getMaxHealth(),
				data
		);
	}
}