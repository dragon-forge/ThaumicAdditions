package dev.zeith.thaumadds;

import net.minecraft.network.chat.*;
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
	
	public static MutableComponent translate(String category, String key)
	{
		return Component.translatable(category + "." + InfoTA.MOD_ID + "." + key);
	}
	
	public static MutableComponent translate(String category, String key, Object... args)
	{
		return Component.translatable(category + "." + InfoTA.MOD_ID + "." + key, args);
	}
	
	public static MutableComponent tooltip(String key)
	{
		return translate("tooltip", key);
	}
	
	public static MutableComponent tooltip(String key, Object... args)
	{
		return translate("tooltip", key, args);
	}
	
	public static MutableComponent chat(String key)
	{
		return translate("chat", key);
	}
	
	public static MutableComponent chat(String key, Object... args)
	{
		return translate("chat", key, args);
	}
}