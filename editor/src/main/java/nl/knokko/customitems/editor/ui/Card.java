package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** Clickable tool card: icon, title, description, and a colored accent strip on the left that grows on hover. */
public class Card extends JComponent {

	private final Icon icon;
	private final String title, description;
	private final Color accent;
	private final Hover hover;

	public Card(Icon icon, String title, String description, Color accent, Runnable action) {
		this.icon = icon;
		this.title = title;
		this.description = description;
		this.accent = accent;
		this.hover = new Hover(this);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setFocusable(true);
		addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) { if (action != null) action.run(); }
		});
		addKeyListener(new KeyAdapter() {
			@Override public void keyPressed(KeyEvent e) {
				if ((e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) && action != null) action.run();
			}
		});
		addFocusListener(new FocusAdapter() {
			@Override public void focusGained(FocusEvent e) { repaint(); }
			@Override public void focusLost(FocusEvent e) { repaint(); }
		});
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(280, 96);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		float t = hover.hover();
		int arc = Theme.RADIUS * 2;
		g2.setColor(Theme.mix(Theme.SURFACE, Theme.SURFACE_HOVER, t));
		g2.fillRoundRect(0, 0, w, h, arc, arc);
		g2.setColor(Theme.mix(Theme.BORDER, accent, t * 0.8f));
		g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
		if (isFocusOwner()) {
			g2.setColor(Theme.alpha(Theme.ACCENT_ALT, 170));
			g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
		}

		// accent strip
		Shape oldClip = g2.getClip();
		g2.clipRect(0, 0, w, h);
		g2.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, w, h, arc, arc));
		g2.setColor(accent);
		g2.fillRect(0, 0, Math.round(4 + 3 * t), h);
		g2.setClip(oldClip);

		// icon tile
		int tile = 44, tx = Theme.SPACE_LG, ty = (h - tile) / 2;
		g2.setColor(Theme.alpha(accent, 40 + Math.round(30 * t)));
		g2.fillRoundRect(tx, ty, tile, tile, Theme.RADIUS * 2, Theme.RADIUS * 2);
		icon.paint(g2, tx + (tile - 24) / 2f, ty + (tile - 24) / 2f, 24, accent);

		int textX = tx + tile + Theme.SPACE;
		g2.setColor(Theme.TEXT);
		g2.setFont(Theme.title(17f));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(title, textX, h / 2 - 4);
		g2.setColor(Theme.TEXT_MUTED);
		g2.setFont(Theme.body(11.5f));
		fm = g2.getFontMetrics();
		g2.drawString(ellipsize(description, fm, w - textX - Theme.SPACE), textX, h / 2 + 16);
		g2.dispose();
	}

	private static String ellipsize(String s, FontMetrics fm, int max) {
		if (fm.stringWidth(s) <= max) return s;
		while (s.length() > 1 && fm.stringWidth(s + "...") > max) s = s.substring(0, s.length() - 1);
		return s + "...";
	}
}
