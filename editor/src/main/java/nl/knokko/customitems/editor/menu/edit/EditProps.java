package nl.knokko.customitems.editor.menu.edit;

import java.awt.Color;
import java.awt.Font;

import nl.knokko.customitems.editor.ui.Theme;
import nl.knokko.gui.color.GuiColor;
import nl.knokko.gui.color.SimpleGuiColor;
import nl.knokko.gui.util.TextBuilder;
import nl.knokko.gui.util.TextBuilder.Properties;

/**
 * Colors and fonts of the screens that still use the old gui library. They are derived from the design tokens of
 * {@link Theme}, so that those screens match the new UI until they are migrated.
 */
public class EditProps {

	public static final Font FONT = Theme.bodyBold(40f);

	private static Color tint(Color tint, float amount) {
		return Theme.mix(Theme.SURFACE_ACTIVE, tint, amount);
	}

	private static Color lighter(Color c) {
		return Theme.mix(c, Color.WHITE, 0.08f);
	}

	private static Properties button(Color back) {
		return Properties.createButton(FONT, back, Theme.BORDER, Theme.TEXT);
	}

	private static Properties text(Color color) {
		return Properties.createText(FONT, color, Properties.TRANSPARENT, -1, -1);
	}

	public static final Properties ERROR = Properties.createText(FONT, Theme.DANGER, Properties.TRANSPARENT, 2048, 256);

	public static final Properties SAVE_BASE = button(tint(Theme.SUCCESS, 0.30f));
	public static final Properties SAVE_HOVER = button(lighter(tint(Theme.SUCCESS, 0.42f)));

	public static final Properties QUIT_BASE = button(tint(Theme.DANGER, 0.30f));
	public static final Properties QUIT_HOVER = button(lighter(tint(Theme.DANGER, 0.42f)));

	public static final Properties CANCEL_BASE = button(Theme.SURFACE);
	public static final Properties CANCEL_HOVER = button(Theme.SURFACE_HOVER);

	public static final Properties BUTTON = button(Theme.SURFACE_ACTIVE);
	public static final Properties HOVER = button(lighter(Theme.SURFACE_ACTIVE));

	public static final Properties LABEL = text(Theme.TEXT);
	public static final Properties LINK_BASE = text(Theme.ACCENT);
	public static final Properties LINK_HOVER = text(Theme.mix(Theme.ACCENT, Color.WHITE, 0.25f));

	public static final Properties EDIT_BASE = Properties.createEdit(FONT, Theme.SURFACE, Theme.BORDER, Theme.TEXT);
	public static final Properties EDIT_ACTIVE = Properties.createEdit(FONT, Theme.SURFACE_HOVER, Theme.ACCENT, Theme.TEXT);

	public static final Properties LONG_EDIT_BASE = new Properties(
			FONT, Theme.TEXT, Theme.SURFACE, Theme.BORDER,
			TextBuilder.HorAlignment.LEFT, TextBuilder.VerAlignment.MIDDLE,
			0.005f, 0.05f, 0.01f, 0.1f, -1, -1
	);

	public static final Properties LONG_EDIT_ACTIVE = new Properties(
			FONT, Theme.TEXT, Theme.SURFACE_HOVER, Theme.ACCENT,
			TextBuilder.HorAlignment.LEFT, TextBuilder.VerAlignment.MIDDLE,
			0.005f, 0.05f, 0.01f, 0.1f, -1, -1
	);

	public static final Properties SELECT_BASE = Properties.createText(FONT, Theme.TEXT, Theme.SURFACE, 512, 128);
	public static final Properties SELECT_HOVER = Properties.createText(FONT, Theme.TEXT, Theme.SURFACE_HOVER, 512, 128);
	public static final Properties SELECT_ACTIVE = Properties.createText(FONT, Theme.TEXT, Theme.SURFACE_ACTIVE, 512, 128);

	public static final Properties CHOOSE_BASE = button(Theme.SURFACE_ACTIVE);
	public static final Properties CHOOSE_HOVER = button(lighter(Theme.SURFACE_ACTIVE));

	public static final GuiColor BACKGROUND = new SimpleGuiColor(Theme.BG.getRed(), Theme.BG.getGreen(), Theme.BG.getBlue());
	public static final GuiColor BACKGROUND2 = new SimpleGuiColor(Theme.SURFACE.getRed(), Theme.SURFACE.getGreen(), Theme.SURFACE.getBlue());
}
