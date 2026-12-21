package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Row of tabs; the selected one is highlighted with the accent color */
class FormTabs extends JPanel {
	private final List<FormTab> tabs = new ArrayList<>();

	FormTabs(List<String> names, int selected, java.util.function.IntConsumer onSelect) {
		super(new FlowLayout(FlowLayout.LEFT, 6, 0));
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(0, -6, 4, 0));
		for (int i = 0; i < names.size(); i++) {
			final int index = i;
			FormTab tab = new FormTab(names.get(i), i == selected, () -> {
				tabs.forEach(t -> t.chosen = t == tabs.get(index));
				repaint();
				onSelect.accept(index);
			});
			tabs.add(tab);
			add(tab);
		}
	}
}

class FormTab extends JComponent {
	private final String name;
	boolean chosen;
	private boolean over;

	FormTab(String name, boolean chosen, Runnable onClick) {
		this.name = name;
		this.chosen = chosen;
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setPreferredSize(new Dimension(getFontMetrics(Theme.bodyBold(13f)).stringWidth(name) + 36, 38));
		addMouseListener(new java.awt.event.MouseAdapter() {
			@Override public void mouseEntered(java.awt.event.MouseEvent e) { over = true; repaint(); }
			@Override public void mouseExited(java.awt.event.MouseEvent e) { over = false; repaint(); }
			@Override public void mouseClicked(java.awt.event.MouseEvent e) { onClick.run(); }
		});
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		if (chosen || over) {
			g2.setColor(chosen ? Theme.SURFACE : Theme.SURFACE_HOVER);
			g2.fillRoundRect(0, 0, w, h, Theme.RADIUS * 2, Theme.RADIUS * 2);
		}
		if (chosen) {
			g2.setColor(Theme.ACCENT);
			g2.fillRoundRect(12, h - 4, w - 24, 3, 3, 3);
		}
		g2.setColor(chosen ? Theme.TEXT : Theme.TEXT_MUTED);
		g2.setFont(Theme.bodyBold(13f));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(name, (w - fm.stringWidth(name)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent() - 1);
		g2.dispose();
	}
}
