package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** Clickable card: icon, title and description. Flat, with a border that brightens on hover. */
public class Card extends JComponent {

	public static final int MIN_WIDTH = 250, HEIGHT = 76;

	private final Icon icon;
	private java.awt.image.BufferedImage sprite;
	private final String title, description;
	private final Hover hover;

	/** A plain choice card: just a title */
	public Card(String title, Runnable action) {
		this(null, title, "", action);
	}

	/** A card showing a pixel-art sprite, when there is one for the title, and the vector icon otherwise */
	public static Card withSprite(Icon fallback, String title, String description, Runnable action) {
		Card card = new Card(fallback, title, description, action);
		card.sprite = PixelArt.forLabel(title);
		return card;
	}

	/** A choice card that shows the sprite of its title, when there is one */
	public static Card choice(String title, Runnable action) {
		Card card = new Card(null, title, "", action);
		card.sprite = PixelArt.forLabel(title);
		return card;
	}

	/** A card without icon, with a title and a short description */
	public Card(String title, String description, Runnable action) {
		this(null, title, description, action);
	}

	public Card(Icon icon, String title, String description, Runnable action) {
		this.icon = icon;
		this.title = title;
		this.description = description;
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
		return new Dimension(MIN_WIDTH, icon == null && sprite == null ? 52 : HEIGHT);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		float t = hover.hover();
		int arc = Theme.RADIUS * 2;
		g2.setColor(Theme.mix(Theme.SURFACE, Theme.SURFACE_HOVER, t));
		g2.fillRoundRect(0, 0, w, h, arc, arc);
		g2.setColor(Theme.mix(Theme.BORDER, Theme.TEXT_DISABLED, t));
		g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
		if (isFocusOwner() && Theme.focusVisible()) {
			g2.setColor(Theme.ACCENT);
			g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
		}

		int tile = icon == null && sprite == null ? 0 : 40, tx = Theme.SPACE_LG - 4, ty = (h - tile) / 2;
		if (sprite != null) {
			g2.setColor(Theme.mix(Theme.BG, Theme.SURFACE_ACTIVE, 0.4f + 0.6f * t));
			g2.fillRoundRect(tx, ty, tile, tile, Theme.RADIUS * 2, Theme.RADIUS * 2);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			int size = 32 + Math.round(4 * t); // the sprite grows a little on hover
			g2.drawImage(sprite, tx + (tile - size) / 2, ty + (tile - size) / 2, size, size, null);
		} else if (icon != null) {
			g2.setColor(Theme.mix(Theme.SURFACE_ACTIVE, Theme.SURFACE_ACTIVE.brighter(), t));
			g2.fillRoundRect(tx, ty, tile, tile, Theme.RADIUS * 2, Theme.RADIUS * 2);
			icon.paint(g2, tx + (tile - 20) / 2f, ty + (tile - 20) / 2f, 20, Theme.mix(Theme.TEXT_MUTED, Theme.ACCENT, t));
		}

		int textX = tile == 0 ? tx : tx + tile + Theme.SPACE;
		int avail = w - textX - Theme.SPACE;
		g2.setColor(Theme.TEXT);
		g2.setFont(Theme.title(14f));
		FontMetrics fm = g2.getFontMetrics();
		if (description.isEmpty()) {
			g2.drawString(ellipsize(title, fm, avail), textX, (h - fm.getHeight()) / 2 + fm.getAscent());
			g2.dispose();
			return;
		}
		g2.drawString(ellipsize(title, fm, avail), textX, h / 2 - 3);
		g2.setColor(Theme.TEXT_MUTED);
		g2.setFont(Theme.body(12f));
		fm = g2.getFontMetrics();
		g2.drawString(ellipsize(description, fm, avail), textX, h / 2 + 15);
		g2.dispose();
	}

	private static String ellipsize(String s, FontMetrics fm, int max) {
		if (fm.stringWidth(s) <= max) return s;
		while (s.length() > 1 && fm.stringWidth(s + "...") > max) s = s.substring(0, s.length() - 1);
		return s + "...";
	}
}
