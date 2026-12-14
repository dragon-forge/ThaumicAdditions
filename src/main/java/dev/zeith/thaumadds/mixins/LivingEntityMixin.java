package dev.zeith.thaumadds.mixins;

import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import dev.zeith.thaumadds.api.aspect.effect.AspectEffectContext;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.init.DataComponentsTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin
{
	@Inject(
			method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;",
			at = @At("HEAD")
	)
	protected void TA_eat(Level pLevel, ItemStack pFood, FoodProperties pFoodProperties, CallbackInfoReturnable<ItemStack> cir)
	{
		EssentiaList salt = pFood.get(DataComponentsTA.VIS_SALT);
		if(salt != null && !salt.isEmpty())
		{
			int maxSalt = pFood.getOrDefault(DataComponentsTA.VIS_SALT_CAPACITY, ItemVisSalt.MAX_VIS);
			AspectUtil.applyAspectEffects(AspectEffectContext.builder(), (LivingEntity) (Object) this, salt.contents(), i -> maxSalt);
		}
	}
}
