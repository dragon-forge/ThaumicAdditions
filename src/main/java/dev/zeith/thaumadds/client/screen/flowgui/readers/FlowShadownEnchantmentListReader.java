package dev.zeith.thaumadds.client.screen.flowgui.readers;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.flowgui.*;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.zeith.hammerlib.abstractions.props.KeyMap;
import org.zeith.hammerlib.annotations.ide.*;
import org.zeith.hammerlib.api.data.IDataNode;
import org.zeith.hammerlib.client.flowgui.reader.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@Namespace(InfoTA.MOD_ID)
@FlowguiReader("shadow_enchantment_list")
public class FlowShadownEnchantmentListReader
		extends FlowListObject16xReader<EnchantmentInstance, GuiShadowEnchantmentObject>
{
	@AllowJS
	@AllowedValues({ })
	public static final @Required("(q) => q.gui.getEnchantments()") String KEY_ASPECT_LIST = "entchantment-list";
	
	@Override
	protected GuiShadowEnchantmentObject readObject(KeyMap map, String name, IDataNode node)
	{
		AtomicReference<GuiShadowEnchantmentObject> self = new AtomicReference<>();
		var ctx = getDriverContext(map, node, self);
		
		GuiShadowEnchantmentObject o = new GuiShadowEnchantmentObject(name);
		Supplier<EnchantmentInstanceList> aspects = ComDrivers.readObject(ctx, KEY_ASPECT_LIST, EnchantmentInstanceList.class);
		o.items = () ->
		{
			var al = aspects.get();
			if(al == null) return List.of();
			return al.enchantments();
		};
		driveList(ctx, o);
		self.set(o);
		
		return o;
	}
}