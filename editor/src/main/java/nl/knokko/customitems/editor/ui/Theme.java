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

	// Surfaces, from the darkest (window background) to the lightest (hovered controls)
	public static final Color BG = new Color(0x0D0E14);
	public static final Color SIDEBAR = new Color(0x11131B);
	public static final Color SURFACE = new Color(0x171A24);
	public static final Color SURFACE_HOVER = new Color(0x1E2230);
	public static final Color SURFACE_ACTIVE = new Color(0x262B3D);
	public static final Color BORDER = new Color(0x2A2F42);

	// Text
	public static final Color TEXT = new Color(0xE6E8F0);
	public static final Color TEXT_MUTED = new Color(0x8A90A6);
	public static final Color TEXT_DISABLED = new Color(0x555B70);

	// Accents
	public static final Color ACCENT = new Color(0x8B5CF6);
	public static final Color ACCENT_ALT = new Color(0x22D3EE);
	public static final Color SUCCESS = new Color(0x34D399);
	public static final Color WARNING = new Color(0xFBBF24);
	public static final Color DANGER = new Color(0xF87171);

	// Radii and spacing (in pixels, before HiDPI scaling which Swing applies by itself)
	public static final int RADIUS_SM = 6;
	public static final int RADIUS = 10;
	public static final int RADIUS_LG = 14;
	public static final int SPACE_XS = 4;
	public static final int SPACE_SM = 8;
	public static final int SPACE = 12;
	public static final int SPACE_LG = 20;
	public static final int SPACE_XL = 32;

	/** Duration of hover/focus transitions, in milliseconds */
	public static final int ANIM_MS = 140;

	private static Font pixel, mono, monoBold;

	/** Pixel-style font for titles */
	public static Font title(float size) {
		return pixel.deriveFont(Font.BOLD, size);
	}

	/** Monospaced font for body text */
	public static Font body(float size) {
		return mono.deriveFont(size);
	}

	public static Font bodyBold(float size) {
		return monoBold.deriveFont(size);
	}

	private static Font load(String name) {
		try (InputStream in = Theme.class.getResourceAsStream("fonts/" + name)) {
			return Font.createFont(Font.TRUETYPE_FONT, in);
		} catch (Exception e) {
			System.err.println("Failed to load font " + name + ": " + e);
			return new Font(Font.MONOSPACED, Font.PLAIN, 12);
		}
	}

	/** Installs the dark look and feel and the design tokens. Must be called once, before creating any window. */
	public static void install() {
		pixel = load("PixelifySans.ttf");
		mono = load("JetBrainsMono-Regular.ttf");
		monoBold = load("JetBrainsMono-Bold.ttf");

		UIManager.put("Component.arc", RADIUS_SM);
		UIManager.put("Button.arc", RADIUS_SM);
		UIManager.put("TextComponent.arc", RADIUS_SM);
		UIManager.put("CheckBox.arc", 4);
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
		UIManager.put("TextField.caretForeground", ACCENT_ALT);
		UIManager.put("TextField.selectionBackground", ACCENT.darker());
		UIManager.put("Button.background", SURFACE);
		UIManager.put("Button.foreground", TEXT);
		UIManager.put("List.background", SURFACE);
		UIManager.put("ComboBox.background", SURFACE);
		UIManager.put("ScrollPane.background", BG);
		UIManager.put("ToolTip.background", SURFACE_ACTIVE);
		UIManager.put("ToolTip.foreground", TEXT);

		FlatDarkLaf.setup();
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
