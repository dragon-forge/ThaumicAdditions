package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.item.armor.effect.*;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface ArmorEffectsTA
{
	@RegistryName("night_vision")
	ArmorEffect NIGHT_VISION = new ArmorEffectNightVision();
	
	@RegistryName("warp_ward")
	ArmorEffect WARP_WARD = new ArmorEffectWarpWard();
	
	@RegistryName("water_breathing")
	ArmorEffect WATER_BREATHING = new ArmorEffectWaterBreathing();
	
	@RegistryName("mending")
	ArmorEffect MENDING = new ArmorEffect();
	
	@RegistryName("farmland_care")
	ArmorEffect FARMLAND_CARE = new ArmorEffect();
	
	@RegistryName("fire_protection")
	ArmorEffect FIRE_PROTECTION = new ArmorEffect();
	
	@RegistryName("fall_protection")
	ArmorEffect FALL_PROTECTION = new ArmorEffect();
	
	@RegistryName("negate_fov_changes")
	ArmorEffect NEGATE_FOV_CHANGES = new ArmorEffect();
	
	@RegistryName("elytra")
	ArmorEffect ELYTRA = new ArmorEffect()
			.withDescriptionId("item.minecraft.elytra");
	
	@RegistryName("adaminite_vampirism")
	ArmorEffect ADAMINITE_VAMPIRISM = createVampirism(0.1F)
			.withSprite(InfoTA.id("vampirism1"));
	
	@RegistryName("adaminite_movement_speed")
	ArmorEffect ADAMINITE_MOVEMENT_SPEED = createMoveSpeed(0.5);
	
	@RegistryName("adaminite_swim_speed")
	ArmorEffect ADAMINITE_SWIM_SPEED = createSwimSpeed(0.5);
	
	@RegistryName("seal_globe_upgrade")
	ArmorEffect SEAL_GLOBE_UPGRADE = new ArmorEffectComponent<>(DataComponentsTA.SEAL_GLOBE_UPGRADE, enabled -> enabled ? Unit.INSTANCE : null)
			.withDescriptionId("item.thaumadds.seal_globe");
	
	@RegistryName("sanity_checker")
	ArmorEffect SANITY_CHECKER = new ArmorEffect()
			.withDescriptionId("item.thaumaturge.sanity_checker");
	
	@RegistryName("goggles_upgrade")
	ArmorEffect GOGGLES_UPGRADE = new ArmorEffectComponent<>(TTDataComponents.GOGGLES_UPGRADE, enabled -> enabled ? Unit.INSTANCE : null)
			.withDescriptionId("item.thaumaturge.goggles_revealing");
	
	@RegistryName("creative_flight")
	ArmorEffect CREATIVE_FLIGHT = new AttributeArmorEffect(() -> NeoForgeMod.CREATIVE_FLIGHT, 1, AttributeModifier.Operation.ADD_VALUE);
	
	@RegistryName("step_assist")
	ArmorEffect STEP_ASSIST = new AttributeArmorEffect(() -> Attributes.STEP_HEIGHT, 0.4, AttributeModifier.Operation.ADD_VALUE);
	
	@RegistryName("mithminite_vampirism")
	ArmorEffect MITHMINITE_VAMPIRISM = createVampirism(0.3F)
			.withSprite(InfoTA.id("vampirism2"));
	
	@RegistryName("mithminite_luck")
	ArmorEffect MITHMINITE_LUCK = new AttributeArmorEffect(() -> Attributes.LUCK, 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	
	@RegistryName("mithminite_movement_speed")
	ArmorEffect MITHMINITE_MOVEMENT_SPEED = createMoveSpeed(1.0);
	
	@RegistryName("mithminite_swim_speed")
	ArmorEffect MITHMINITE_SWIM_SPEED = createSwimSpeed(1.0);
	
	@RegistryName("mithminite_health")
	AttributeArmorEffect MITHMINITE_HEALTH = new AttributeArmorEffect(() -> Attributes.MAX_HEALTH, 20, AttributeModifier.Operation.ADD_VALUE);
	
	@RegistryName("mithminite_debuff_neutralizer")
	ArmorEffect MITHMINITE_DEBUFF_NEUTRALIZER = new ArmorEffectDebuffNeutralizer();
	
	@RegistryName("mithminite_boots_boost")
	ArmorEffectAccelerate MITHMINITE_BOOTS_BOOST = new ArmorEffectAccelerate(0.03F, 0.06F, 0.03F);
	
	@RegistryName("mithminite_boots_jump_boost")
	ArmorEffectJumpBoost MITHMINITE_BOOTS_JUMP_BOOST = new ArmorEffectJumpBoost(0.275);
	
	@RegistryName("mithminite_vibration_silencer")
	ArmorEffect VIBRATION_SILENCER = new ArmorEffectVibrationSilencer(0.25F)
			.withSprite(InfoTA.id("vibration_silencer"));
	
	static ArmorEffect createMoveSpeed(double amount)
	{
		return new AttributeArmorEffect(() -> Attributes.MOVEMENT_SPEED, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
				.withDescriptionId("armor_effect.thaumadds.movement_speed")
				.withSprite(InfoTA.id("movement_speed"));
	}
	
	static ArmorEffect createSwimSpeed(double amount)
	{
		return new AttributeArmorEffect(() -> NeoForgeMod.SWIM_SPEED, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
				.withDescriptionId("armor_effect.thaumadds.swim_speed")
				.withSprite(InfoTA.id("swim_speed"));
	}
	
	static ArmorEffect createVampirism(float mult)
	{
		return new ArmorEffectVampirism(mult);
	}
}