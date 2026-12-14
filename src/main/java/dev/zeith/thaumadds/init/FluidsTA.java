package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.content.fluid.FluidCrystalWaterSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.fluids.FluidType;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.api.fluid.FluidFactory;

@SimplyRegister
public interface FluidsTA
{
	@RegistryName("crystal_water")
	FluidFactory CRYSTAL_WATER = FluidFactory
			.builder(FluidType.Properties
					.create()
					.rarity(Rarity.UNCOMMON)
			)
			.propertyModifier(p -> p.tickRate(7))
			.withBlock()
			.withBucket()
			.withSource(FluidCrystalWaterSource::new)
			.addToTab(ThaumicAdditions.MOD_TAB)
			.withRenderType(() -> RenderType::translucent)
			.build();
}