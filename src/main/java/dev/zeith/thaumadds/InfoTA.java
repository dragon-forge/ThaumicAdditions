package dev.zeith.thaumadds;

import net.minecraft.resources.ResourceLocation;
import org.zeith.hammerlib.util.mcf.Resources;

public class InfoTA
{
	public static final String MOD_ID = "thaumadds";
	public static final int AURA_COLOR = 0xFF_B59ED9;
	
	public static ResourceLocation id(String path)
	{
		return Resources.location(MOD_ID, path);
	}
	
	public static ResourceLocation tx(String path)
	{
		return id("textures/" + path + ".png");
	}
	
	public static boolean modSystemProperty(String prop)
	{
		return Boolean.getBoolean(MOD_ID + "." + prop);
	}
}