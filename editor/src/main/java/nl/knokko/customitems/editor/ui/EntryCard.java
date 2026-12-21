package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.collection.DedicatedCollectionEdit;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

/**
 * Card for one element of a collection: thumbnail, name, and (on hover) edit/copy/delete buttons. Clicking the
 * card edits the element.
 */
public class EntryCard extends JComponent {

	private static final int BTN = 26;

	private final DedicatedCollectionEdit.Entry entry;
	private final Hover hover;
	private final Runnable onCopy, onDelete;
	private int hoveredButton = -1; // 0 = edit, 1 = copy, 2 = delete

	public EntryCard(DedicatedCollectionEdit.Entry entry, Runnable onCopy, Runnable onDelete) {
		this.entry = entry;
		this.onCopy = onCopy;
		this.onDelete = onDelete;
		this.hover = new Hover(this);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setFocusable(true);
		setToolTipText(entry.label());
		addMouseMotionListener(new MouseMotionAdapter() {
			@Override public void mouseMoved(MouseEvent e) {
				int h = buttonAt(e.getX(), e.getY());
				if (h != hoveredButton) { hoveredButton = h; repaint(); }
			}
		});
		addMouseListener(new MouseAdapter() {
			@Override public void mouseExited(MouseEvent e) { hoveredButton = -1; repaint(); }
			@Override public void mouseClicked(MouseEvent e) { activate(buttonAt(e.getX(), e.getY())); }
		});
		addKeyListener(new KeyAdapter() {
			@Override public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER && entry.canEdit()) entry.edit().run();
				else if (e.getKeyCode() == KeyEvent.VK_DELETE && entry.canDelete()) onDelete.run();
			}
		});
		addFocusListener(new FocusAdapter() {
			@Override public void focusGained(FocusEvent e) { repaint(); }
			@Override public void focusLost(FocusEvent e) { repaint(); }
		});
	}

	private boolean hasCopy() { return entry.copyMode() != DedicatedCollectionEdit.CopyMode.DISABLED; }

	/** Index of the small button at the given position, or -1 */
	private int buttonAt(int x, int y) {
		if (hover.hover() < 0.5f && !contains(x, y)) return -1;
		int slots = (entry.canEdit() ? 1 : 0) + (hasCopy() ? 1 : 0) + (entry.canDelete() ? 1 : 0);
		int by = (getHeight() - BTN) / 2;
		int bx = getWidth() - 10 - slots * (BTN + 2);
		if (y < by || y > by + BTN) return -1;
		int slot = 0;
		for (int id = 0; id < 3; id++) {
			if (!present(id)) continue;
			int x0 = bx + slot * (BTN + 2);
			if (x >= x0 && x < x0 + BTN) return id;
			slot++;
		}
		return -1;
	}

	private boolean present(int id) {
		return id == 0 ? entry.canEdit() : id == 1 ? hasCopy() : entry.canDelete();
	}

	private void activate(int button) {
		if (button == 1) onCopy.run();
		else if (button == 2) onDelete.run();
		else if (entry.canEdit()) entry.edit().run();
	}

	@Override
	public Dimension getPreferredSize() {
		return new Dimension(Card.MIN_WIDTH, Card.HEIGHT);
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

		int tile = 48, tx = 14, ty = (h - tile) / 2;
		g2.setColor(Theme.BG);
		g2.fillRoundRect(tx, ty, tile, tile, Theme.RADIUS * 2, Theme.RADIUS * 2);
		BufferedImage img = entry.icon();
		if (img != null) {
			// crisp (nearest neighbour) scaling keeps pixel art sharp
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			int size = 36;
			double scale = Math.min((double) size / img.getWidth(), (double) size / img.getHeight());
			int dw = Math.max(1, (int) Math.round(img.getWidth() * scale)), dh = Math.max(1, (int) Math.round(img.getHeight() * scale));
			g2.drawImage(img, tx + (tile - dw) / 2, ty + (tile - dh) / 2, dw, dh, null);
		} else {
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			g2.drawImage(PixelArt.get("gem"), tx + 8, ty + 8, 32, 32, null); // no texture yet: a neutral sprite
		}

		int textX = tx + tile + Theme.SPACE;
		int slots = (entry.canEdit() ? 1 : 0) + (hasCopy() ? 1 : 0) + (entry.canDelete() ? 1 : 0);
		int avail = w - textX - Theme.SPACE - (t > 0.01f ? slots * (BTN + 2) : 0);
		g2.setColor(Theme.TEXT);
		g2.setFont(Theme.bodyBold(13.5f));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(ellipsize(entry.label(), fm, avail), textX, (h - fm.getHeight()) / 2 + fm.getAscent());

		if (t > 0.01f) {
			int by = (h - BTN) / 2;
			int bx = w - 10 - slots * (BTN + 2);
			int slot = 0;
			Icon[] icons = {Icon.EDIT, Icon.COPY, Icon.TRASH};
			for (int id = 0; id < 3; id++) {
				if (!present(id)) continue;
				int x0 = bx + slot++ * (BTN + 2);
				boolean over = id == hoveredButton;
				if (over) {
					g2.setColor(id == 2 ? Theme.mix(Theme.SURFACE, Theme.DANGER, 0.35f) : Theme.SURFACE_ACTIVE);
					g2.fillRoundRect(x0, by, BTN, BTN, Theme.RADIUS * 2, Theme.RADIUS * 2);
				}
				Color c = over ? (id == 2 ? Theme.DANGER : Theme.TEXT) : Theme.TEXT_MUTED;
				icons[id].paint(g2, x0 + (BTN - 16) / 2f, by + (BTN - 16) / 2f, 16, Theme.alpha(c, Math.round(255 * t)));
			}
		}
		g2.dispose();
	}

	private static String ellipsize(String s, FontMetrics fm, int max) {
		if (fm.stringWidth(s) <= max) return s;
		while (s.length() > 1 && fm.stringWidth(s + "...") > max) s = s.substring(0, s.length() - 1);
		return s + "...";
	}
}
