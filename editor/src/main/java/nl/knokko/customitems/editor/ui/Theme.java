package nl.knokko.customitems.editor.ui;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;

/**
 * Design tokens of the Editor: colors, radii, spacing and fonts. Every component of the new UI reads its values from
 * here, so the whole application can be re-skinned in one place.
 */
public final class Theme {

	private Theme() {}

	// Neutral dark surfaces, from the darkest (sidebar) to the lightest (active controls)
	public static final Color SIDEBAR = new Color(0x161719);
	public static final Color BG = new Color(0x1C1D20);
	public static final Color SURFACE = new Color(0x242529);
	public static final Color SURFACE_HOVER = new Color(0x2C2E33);
	public static final Color SURFACE_ACTIVE = new Color(0x34363C);
	public static final Color BORDER = new Color(0x303238);

	// Text
	public static final Color TEXT = new Color(0xE4E6EA);
	public static final Color TEXT_MUTED = new Color(0x9BA1AB);
	public static final Color TEXT_DISABLED = new Color(0x5F646D);

	// One single accent, plus muted status colors
	public static final Color ACCENT = new Color(0x3D8BFD);
	public static final Color SUCCESS = new Color(0x4FB07F);
	public static final Color WARNING = new Color(0xD6A547);
	public static final Color DANGER = new Color(0xE0645C);

	// Radii and spacing (in pixels, before HiDPI scaling which Swing applies by itself)
	public static final int RADIUS_SM = 4;
	public static final int RADIUS = 6;
	public static final int RADIUS_LG = 8;
	public static final int SPACE_XS = 4;
	public static final int SPACE_SM = 8;
	public static final int SPACE = 12;
	public static final int SPACE_LG = 20;
	public static final int SPACE_XL = 32;

	/** Duration of hover/focus transitions, in milliseconds */
	public static final int ANIM_MS = 120;

	private static Font regular, medium, semibold;

	/** Font for titles and headings */
	public static Font title(float size) {
		ensureFonts();
		return semibold.deriveFont(size);
	}

	/** Font for body text */
	public static Font body(float size) {
		ensureFonts();
		return regular.deriveFont(size);
	}

	/** Font for labels and buttons */
	public static Font bodyBold(float size) {
		ensureFonts();
		return medium.deriveFont(size);
	}

	/** Loads the fonts if that didn't happen yet (the legacy screens may ask for a font before install() ran) */
	private static void ensureFonts() {
		if (regular == null) {
			regular = load("Inter-Regular.ttf");
			medium = load("Inter-Medium.ttf");
			semibold = load("Inter-SemiBold.ttf");
		}
	}

	private static Font load(String name) {
		try (InputStream in = Theme.class.getResourceAsStream("fonts/" + name)) {
			Font font = Font.createFont(Font.TRUETYPE_FONT, in);
			// registering lets `new Font(font.getFontName(), ...)` find it, which the legacy text renderer does
			GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
			return font;
		} catch (Exception e) {
			System.err.println("Failed to load font " + name + ": " + e);
			return new Font(Font.SANS_SERIF, Font.PLAIN, 12);
		}
	}

	private static boolean keyboardMode;

	/** True when the user navigates with the keyboard, so that focus rings are shown (they are noise for mouse users) */
	public static boolean focusVisible() {
		return keyboardMode;
	}

	/** Installs the dark look and feel and the design tokens. Must be called once, before creating any window. */
	public static void install() {
		ensureFonts();

		UIManager.put("Component.arc", RADIUS_SM);
		UIManager.put("Button.arc", RADIUS_SM);
		UIManager.put("Component.borderColor", BORDER);
		UIManager.put("TextComponent.arc", RADIUS_SM);
		UIManager.put("CheckBox.arc", 3);
		UIManager.put("ScrollBar.thumbArc", 999);
		UIManager.put("ScrollBar.width", 10);
		UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
		UIManager.put("Component.focusWidth", 1);
		UIManager.put("Component.focusColor", ACCENT);
		UIManager.put("Component.borderColor", BORDER);
		UIManager.put("Component.accentColor", ACCENT);
		UIManager.put("defaultFont", body(13f));
		UIManager.put("Panel.background", BG);
		UIManager.put("Label.foreground", TEXT);
		UIManager.put("TextField.background", SURFACE);
		UIManager.put("TextField.foreground", TEXT);
		UIManager.put("TextField.caretForeground", TEXT);
		UIManager.put("TextField.selectionBackground", mix(BG, ACCENT, 0.55f));
		UIManager.put("Button.background", SURFACE);
		UIManager.put("Button.foreground", TEXT);
		UIManager.put("List.background", SURFACE);
		UIManager.put("ComboBox.background", SURFACE);
		UIManager.put("ScrollPane.background", BG);
		UIManager.put("ToolTip.background", SURFACE_ACTIVE);
		UIManager.put("ToolTip.foreground", TEXT);

		FlatDarkLaf.setup();
		Toolkit.getDefaultToolkit().addAWTEventListener(e -> {
			if (e.getID() == java.awt.event.KeyEvent.KEY_PRESSED) keyboardMode = true;
			else if (e.getID() == java.awt.event.MouseEvent.MOUSE_PRESSED) keyboardMode = false;
		}, AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK);
	}

	/** Linear interpolation between two colors, t in [0,1] */
	public static Color mix(Color a, Color b, float t) {
		return new Color(
				Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
				Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t)
		);
	}

	public static Color alpha(Color c, int alpha) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}

	/** Enables anti-aliasing for custom painting */
	public static Graphics2D smooth(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		return g2;
	}
}
