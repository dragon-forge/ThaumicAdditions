package dev.zeith.thaumadds.client.screen.flowgui.readers;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.flowgui.GuiAspectListObject;
import org.zeith.hammerlib.abstractions.props.KeyMap;
import org.zeith.hammerlib.annotations.ide.*;
import org.zeith.hammerlib.api.data.IDataNode;
import org.zeith.hammerlib.client.flowgui.reader.*;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@Namespace(InfoTA.MOD_ID)
@FlowguiReader("aspect_list")
public class FlowAspectListReader
		extends FlowListObject16xReader<AspectInstance, GuiAspectListObject>
{
	@AllowJS
	@AllowedValues({ })
	public static final @Required("(q) => q.gui.getAspects()") String KEY_ASPECT_LIST = "aspect-list";
	
	@Override
	protected GuiAspectListObject readObject(KeyMap map, String name, IDataNode node)
	{
		AtomicReference<GuiAspectListObject> self = new AtomicReference<>();
		var ctx = getDriverContext(map, node, self);
		
		GuiAspectListObject o = new GuiAspectListObject(name);
		Supplier<AspectList> aspects = ComDrivers.readObject(ctx, KEY_ASPECT_LIST, AspectList.class);
		o.items = () ->
		{
			var al = aspects.get();
			if(al == null) return List.of();
			return al.entries();
		};
		driveList(ctx, o);
		self.set(o);
		
		return o;
	}
}