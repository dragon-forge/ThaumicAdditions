package dev.zeith.thaumadds.content.item.belt;

import com.google.common.collect.*;
import com.leclowndu93150.thaumaturge.api.items.*;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.content.item.base.ItemBaseRechargeable;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.zeith.hammerlib.api.fml.IRegisterListener;
import org.zeith.hammerlib.core.adapter.TagAdapter;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public abstract class ItemBeltBase
		extends ItemBaseRechargeable
		implements ICurioItem, IRegisterListener
{
	public static final String SLOT_ID = "belt";
	
	protected static final int ENERGY_PER_CHARGE = 60;
	private static final float AIR_CONTROL_BONUS = 0.03F;
	
	protected final float groundBoost, jumpBoost;
	
	public final int maxCharge;
	
	protected final Multimap<Holder<Attribute>, AttributeModifier> attributes = LinkedHashMultimap.create();
	
	public ItemBeltBase(Rarity rarity, int maxCharge, float groundBoost, float jumpBoost)
	{
		super(new Item.Properties().stacksTo(1).rarity(rarity));
		this.maxCharge = maxCharge;
		this.groundBoost = groundBoost;
		this.jumpBoost = jumpBoost;
		
		// Add to curios:belt item tag so it can be equipped
		TagAdapter.bind(CuriosTags.BELT, this);
	}
	
	@Override
	public ChargeProfile getChargeProfile()
	{
		return new ChargeProfile(maxCharge, ChargeDisplay.ALWAYS);
	}
	
	@Override
	public void onPreRegistered(ResourceLocation id)
	{
		attributes.clear();
		attributes.put(NeoForgeMod.SWIM_SPEED, new AttributeModifier(id.withSuffix("/swim_speed"), groundBoost * 5, AttributeModifier.Operation.ADD_VALUE));
		attributes.put(Attributes.STEP_HEIGHT, new AttributeModifier(id.withSuffix("/step"), 0.5F, AttributeModifier.Operation.ADD_VALUE));
		attributes.put(Attributes.JUMP_STRENGTH, new AttributeModifier(id.withSuffix("/jump"), jumpBoost, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
	}
	
	public static boolean isActive(Player player, ItemStack stack)
	{
		if(RechargeAccess.storedVis(stack) <= 0) return false;
		return !player.getAbilities().flying && !player.isFallFlying();
	}
	
	@Override
	public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, ResourceLocation id, ItemStack stack)
	{
		Multimap<Holder<Attribute>, AttributeModifier> attribs = ICurioItem.super.getAttributeModifiers(slotContext, id, stack);
		int energy = stack.getOrDefault(TTDataComponents.ENERGY, 0);
		if(energy > 0) attribs.putAll(attributes);
		return attribs;
	}
	
	protected void consumeEnergy(Player player, ItemStack stack)
	{
		int energy = stack.getOrDefault(TTDataComponents.ENERGY, 0);
		
		if(energy > 0)
		{
			if(!player.isCreative())
				--energy;
		}
		
		if(energy <= 0 && (player.isCreative() || RechargeAccess.spendVis(stack, 1)))
			energy = ENERGY_PER_CHARGE;
		
		stack.set(TTDataComponents.ENERGY, energy);
	}
	
	@Override
	public void curioTick(SlotContext slotContext, ItemStack stack)
	{
		if(!(slotContext.entity() instanceof Player player)) return;
		
		boolean server = !player.level().isClientSide();
		
		if(server && player.tickCount % 20 == 0)
			consumeEnergy(player, stack);
		
		boolean active = isActive(player, stack);
		
		onServerTick(player, stack, active);
		
		if(!active || player.isPassenger() || player.isInWater()) return;
		
		if(player.xxa != 0.0F || player.zza != 0.0F)
		{
			float boost = AIR_CONTROL_BONUS;
			if(player.onGround()) boost = groundBoost;
			player.moveRelative(boost, new Vec3(player.xxa, 0.0, player.zza));
		}
	}
	
	protected void onServerTick(Player player, ItemStack stack, boolean active)
	{
	}
	
	public float updateFallDistance(LivingEntity player, ItemStack belt, float fallDistance)
	{
		return fallDistance;
	}
}