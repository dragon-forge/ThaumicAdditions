package dev.zeith.thaumadds.client.screen.flowgui.readers;

import dev.zeith.thaumadds.client.screen.flowgui.GuiListObject16x;
import org.zeith.hammerlib.annotations.ide.*;
import org.zeith.hammerlib.client.flowgui.reader.*;

import static org.zeith.hammerlib.client.flowgui.reader.ComDrivers.*;

public abstract class FlowListObject16xReader<E, T extends GuiListObject16x<T, E>>
		extends GuiReader<T>
{
	@AllowJS
	@AllowedValues({ })
	public static final @Required("(q) => q.gui.getAspects()") String KEY_ASPECT_LIST = "aspect-list";
	
	@AllowJS
	@Suggestions({"true", "false"})
	@AllowedValues(AllowedValues.BOOLEAN)
	public static final String KEY_HOVERABLE = "hoverable";
	
	@AllowJS
	@Suggestions({"true", "false"})
	@AllowedValues(AllowedValues.BOOLEAN)
	public static final String KEY_ALWAYS_SCROLLABLE = "always-scrollable";
	
	@AllowJS
	@Suggestions({"true", "false"})
	@AllowedValues(AllowedValues.BOOLEAN)
	public static final String KEY_OFFER_INGREDIENT = "offer-ingredient";
	
	@AllowJS
	@AllowedValues(AllowedValues.POSITIVE_INTEGERS)
	public static final @Required("8") String KEY_COLUMNS = "columns";
	
	@AllowJS
	@AllowedValues(AllowedValues.POSITIVE_INTEGERS)
	public static final @Required("4") String KEY_ROWS = "rows";
	
	@AllowJS
	@AllowedValues({AllowedValues.POSITIVE_INTEGERS, "^0$"})
	public static final String KEY_PADDING = "padding";
	
	protected void driveList(DriverContext ctx, T o)
	{
		driveBool(ctx, KEY_HOVERABLE, true, false, o::hoverable);
		driveBool(ctx, KEY_ALWAYS_SCROLLABLE, false, false, o::alwaysScrollable);
		driveBool(ctx, KEY_OFFER_INGREDIENT, true, false, o::provideIngredient);
		driveInt(ctx, KEY_COLUMNS, 8, false, o::colCount);
		driveInt(ctx, KEY_ROWS, 4, false, o::rowCount);
		driveInt(ctx, KEY_PADDING, 2, false, o::padding);
	}
}
