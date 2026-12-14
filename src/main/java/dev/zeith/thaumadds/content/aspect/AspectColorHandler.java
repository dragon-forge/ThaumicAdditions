package dev.zeith.thaumadds.content.aspect;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import net.minecraft.util.Mth;
import org.zeith.hammerlib.util.colors.*;

public class AspectColorHandler
{
	public static int transform(IAspect aspect, int prevColor)
	{
		return switch(aspect.tag())
		{
			case "caeles" -> Rainbow.doIt(0L, 20000L);
			case "draco" -> ColorHelper.multiply(prevColor, 0.8F + 0.2F * pulse(500));
			default -> prevColor;
		};
	}
	
	public static float pulse(int speedMS)
	{
		return 0.5F + Mth.sin(Mth.DEG_TO_RAD * 2 * (System.currentTimeMillis() % (speedMS * 4L) / (float) speedMS * 90.0F)) * 0.5F;
	}
}