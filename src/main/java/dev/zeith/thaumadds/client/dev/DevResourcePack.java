package dev.zeith.thaumadds.client.dev;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.*;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.util.mcf.ModHelper;

import java.nio.file.*;
import java.util.Optional;

public class DevResourcePack
		extends PathPackResources
{
	public DevResourcePack(PackLocationInfo info, Path source)
	{
		super(info, source);
	}
	
	public static DevResourcePack create()
	{
		var resources = findSrcMainResources();
		if(resources == null) return null;
		return new DevResourcePack(new PackLocationInfo(
				"00.dev-ta",
				Component.literal("Dev Resources"),
				PackSource.BUILT_IN,
				Optional.empty()
		), resources);
	}
	
	@Nullable
	public static Path findSrcMainResources()
	{
		var main = findSrcMain();
		return main != null ? main.resolve("resources") : null;
	}
	
	@Nullable
	public static Path findSrcMain()
	{
		if(ModHelper.inDev())
		{
			var pth = FMLPaths.GAMEDIR.get();
			if(pth == null) pth = Path.of(".").toAbsolutePath();
			while(pth != null)
			{
				pth = pth.getParent();
				if(pth == null) break;
				var main = pth.resolve("src").resolve("main");
				if(Files.isDirectory(main)
				   && Files.isDirectory(main.resolve("java"))
				   && Files.isDirectory(main.resolve("resources"))
				) return main;
			}
		}
		return null;
	}
}