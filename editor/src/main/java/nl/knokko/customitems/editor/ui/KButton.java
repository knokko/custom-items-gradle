package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Flat button with animated hover/press states and an optional vector icon. */
public class KButton extends JButton {

	public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

	private final Kind kind;
	private final Icon icon;
	private final Hover hover;

	public KButton(String text, Icon icon, Kind kind, Runnable action) {
		super(text);
		this.kind = kind;
		this.icon = icon;
		this.hover = new Hover(this);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
		setOpaque(false);
		setFont(Theme.bodyBold(13f));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setMargin(new Insets(8, 16, 8, 16));
		if (action != null) addActionListener(e -> action.run());
	}

	public KButton(String text, Kind kind, Runnable action) {
		this(text, null, kind, action);
	}

	@Override
	public Dimension getPreferredSize() {
		FontMetrics fm = getFontMetrics(getFont());
		int w = fm.stringWidth(getText()) + 36 + (icon != null ? 24 : 0);
		return new Dimension(w, 36);
	}

	private Color base() {
		return switch (kind) {
			case PRIMARY -> Theme.ACCENT;
			case DANGER -> Theme.mix(Theme.SURFACE, Theme.DANGER, 0.25f);
			case SECONDARY -> Theme.SURFACE;
			case GHOST -> Theme.alpha(Theme.SURFACE, 0);
		};
	}

	private Color hovered() {
		return switch (kind) {
			case PRIMARY -> Theme.mix(Theme.ACCENT, Color.WHITE, 0.18f);
			case DANGER -> Theme.mix(Theme.SURFACE, Theme.DANGER, 0.45f);
			case SECONDARY, GHOST -> Theme.SURFACE_ACTIVE;
		};
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		Color bg = blend(base(), hovered(), hover.hover());
		if (!isEnabled()) bg = Theme.alpha(bg, 90);
		int inset = Math.round(hover.press());
		g2.setColor(bg);
		g2.fillRoundRect(0, inset, w, h - 2 * inset, Theme.RADIUS_SM * 2, Theme.RADIUS_SM * 2);
		if (kind != Kind.PRIMARY) {
			g2.setColor(Theme.mix(Theme.BORDER, Theme.ACCENT, hover.hover() * 0.7f));
			g2.drawRoundRect(0, inset, w - 1, h - 1 - 2 * inset, Theme.RADIUS_SM * 2, Theme.RADIUS_SM * 2);
		}
		if (isFocusOwner()) {
			g2.setColor(Theme.alpha(Theme.ACCENT_ALT, 160));
			g2.drawRoundRect(1, 1, w - 3, h - 3, Theme.RADIUS_SM * 2, Theme.RADIUS_SM * 2);
		}
		Color fg = !isEnabled() ? Theme.TEXT_DISABLED : (kind == Kind.PRIMARY ? Color.WHITE : Theme.TEXT);
		g2.setFont(getFont());
		FontMetrics fm = g2.getFontMetrics();
		int contentW = fm.stringWidth(getText()) + (icon != null ? 24 : 0);
		int x = (w - contentW) / 2;
		if (icon != null) {
			icon.paint(g2, x, (h - 16) / 2f, 16, fg);
			x += 24;
		}
		g2.setColor(fg);
		g2.drawString(getText(), x, (h - fm.getHeight()) / 2 + fm.getAscent());
		g2.dispose();
	}

	private static Color blend(Color a, Color b, float t) {
		return new Color(
				Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
				Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
				Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
				Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t)
		);
	}
}
