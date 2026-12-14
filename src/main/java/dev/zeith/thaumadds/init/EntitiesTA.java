package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.content.entity.*;
import net.minecraft.world.entity.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface EntitiesTA
{
	@RegistryName("chester")
	EntityType<EntityChester> CHESTER = EntityType.Builder
			.of(EntityChester::new, MobCategory.MISC)
			.sized(0.8F, 0.95F)
			.build("chester");
	
	@RegistryName("essentia_shot")
	EntityType<EntityEssentiaShot> ESSENTIA_SHOT = EntityType.Builder
			.of(EntityEssentiaShot::new, MobCategory.MISC)
			.sized(0.25F, 0.25F)
			.build("essentia_shot");
	
	static void registerAttributes(EntityAttributeCreationEvent e)
	{
		e.put(CHESTER, EntityChester.createAttributes().build());
	}
}