package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.api.aspect.AspectUnit;
import dev.zeith.thaumadds.content.data.CapturedEntity;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import dev.zeith.thaumadds.util.world.StoredItem;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.*;
import net.minecraft.util.Unit;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.api.registrars.Registrar;

@SimplyRegister
public interface DataComponentsTA
{
	@RegistryName("seal_globe_upgrade")
	Registrar<DataComponentType<Unit>> SEAL_GLOBE_UPGRADE = Registrar.dataComponentType(b -> b.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));
	
	@RegistryName("aspect_type")
	Registrar<DataComponentType<AspectUnit>> ASPECT_TYPE = Registrar.dataComponentType(b -> b.persistent(AspectUnit.CODEC).networkSynchronized(AspectUnit.STREAM_CODEC));
	
	@RegistryName("vis_salt")
	Registrar<DataComponentType<EssentiaList>> VIS_SALT = Registrar.dataComponentType(b -> b.persistent(EssentiaList.CODEC).networkSynchronized(EssentiaList.STREAM_CODEC));
	
	@RegistryName("vis_salt_capacity")
	Registrar<DataComponentType<Integer>> VIS_SALT_CAPACITY = Registrar.dataComponentType(b -> b.persistent(Codec.intRange(0, Short.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT));
	
	@RegistryName("phantom")
	Registrar<DataComponentType<Boolean>> PHANTOM = Registrar.dataComponentType(b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

	@RegistryName("disable_armor_effect")
	Registrar<DataComponentType<Boolean>> DISABLE_ARMOR_EFFECT = Registrar.dataComponentType(b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
	
	@RegistryName("variable_int")
	Registrar<DataComponentType<Integer>> VARIABLE_INT = Registrar.dataComponentType(b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
	
	@RegistryName("stored")
	Registrar<DataComponentType<StoredItem>> STORED = Registrar.dataComponentType(b -> b.persistent(StoredItem.CODEC).networkSynchronized(StoredItem.STREAM_CODEC));
	
	@RegistryName("vis_payload")
	Registrar<DataComponentType<Integer>> VIS_PAYLOAD = Registrar.dataComponentType(b -> b.persistent(Codec.intRange(0, 32)).networkSynchronized(ByteBufCodecs.VAR_INT));
	
	@RegistryName("shadow_beam_charge")
	Registrar<DataComponentType<Integer>> SHADOW_BEAM_CHARGE = Registrar.dataComponentType(b -> b.persistent(Codec.intRange(0, 500)).networkSynchronized(ByteBufCodecs.VAR_INT));
	
	@RegistryName("active_armor_effects")
	Registrar<DataComponentType<ActiveArmorEffectMap>> ACTIVE_ARMOR_EFFECTS = ArmorEffectManager.ACTIVE_ARMOR_EFFECTS;
	
	@RegistryName("all_armor_effects")
	Registrar<DataComponentType<ArmorEffectList>> ALL_ARMOR_EFFECTS = ArmorEffectManager.ALL_ARMOR_EFFECTS;
	
	@RegistryName("swinging")
	Registrar<DataComponentType<Boolean>> SWINGING = Registrar.dataComponentType(b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
	
	@RegistryName("captured_entity")
	Registrar<DataComponentType<CapturedEntity>> CAPTURED_ENTITY = Registrar.dataComponentType(b -> b.persistent(CapturedEntity.CODEC).networkSynchronized(CapturedEntity.STREAM_CODEC_WITHOUT_DATA));
}
