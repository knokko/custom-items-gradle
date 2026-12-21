package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/** One entry of the sidebar: icon + label (the label is hidden in compact mode), animated hover. */
public class NavButton extends JComponent {

	private final Icon icon;
	private final String label;
	private final Hover hover;
	private boolean selected, compact;
	private Runnable action;

	public NavButton(Icon icon, String label, Runnable action) {
		this.icon = icon;
		this.label = label;
		this.action = action;
		this.hover = new Hover(this);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setFocusable(true);
		setToolTipText(label);
		setPreferredSize(new Dimension(Sidebar.WIDTH, 34));
		setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		addMouseListener(new MouseAdapter() {
			@Override public void mouseClicked(MouseEvent e) { if (NavButton.this.action != null) NavButton.this.action.run(); }
		});
		addKeyListener(new KeyAdapter() {
			@Override public void keyPressed(KeyEvent e) {
				if ((e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) && NavButton.this.action != null) NavButton.this.action.run();
			}
		});
		addFocusListener(new FocusAdapter() {
			@Override public void focusGained(FocusEvent e) { repaint(); }
			@Override public void focusLost(FocusEvent e) { repaint(); }
		});
	}

	public void setAction(Runnable action) {
		this.action = action;
	}

	public void setSelected(boolean selected) {
		this.selected = selected;
		repaint();
	}

	public void setCompact(boolean compact) {
		this.compact = compact;
		setPreferredSize(new Dimension(compact ? Sidebar.COMPACT_WIDTH : Sidebar.WIDTH, 34));
		revalidate();
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		float t = hover.hover();
		Color bg = selected ? Theme.SURFACE_ACTIVE : Theme.mix(Theme.SIDEBAR, Theme.SURFACE_HOVER, t);
		g2.setColor(bg);
		g2.fillRoundRect(8, 1, w - 16, h - 2, Theme.RADIUS * 2, Theme.RADIUS * 2);
		if (selected) {
			g2.setColor(Theme.ACCENT);
			g2.fillRoundRect(8, 8, 3, h - 16, 3, 3);
		}
		if (isFocusOwner() && Theme.focusVisible()) {
			g2.setColor(Theme.ACCENT);
			g2.drawRoundRect(8, 1, w - 17, h - 3, Theme.RADIUS * 2, Theme.RADIUS * 2);
		}
		Color fg = selected ? Theme.TEXT : Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, t);
		float iconX = compact ? (w - 18) / 2f : 20;
		icon.paint(g2, iconX, (h - 18) / 2f, 18, fg);
		if (!compact) {
			g2.setColor(fg);
			g2.setFont(selected ? Theme.bodyBold(13f) : Theme.body(13f));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(label, 48, (h - fm.getHeight()) / 2 + fm.getAscent());
		}
		g2.dispose();
	}
}
