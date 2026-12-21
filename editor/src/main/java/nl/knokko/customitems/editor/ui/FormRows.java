package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Stacks its rows at the full width; each row gets the height it needs at that width (rows may wrap) */
class FormRows extends JPanel {
	FormRows() {
		super(null);
		setOpaque(false);
		setLayout(new LayoutManager() {
			@Override public void addLayoutComponent(String name, Component comp) {}
			@Override public void removeLayoutComponent(Component comp) {}
			@Override public Dimension minimumLayoutSize(Container p) { return new Dimension(200, 0); }
			@Override public Dimension preferredLayoutSize(Container p) {
				return new Dimension(200, place(p, Math.max(200, p.getWidth()), false));
			}
			@Override public void layoutContainer(Container p) { place(p, p.getWidth(), true); }
		});
	}

	private static int place(Container p, int width, boolean apply) {
		int y = 0;
		for (Component row : p.getComponents()) {
			if (!row.isVisible()) continue;
			row.setSize(width, 1);
			int h = row.getPreferredSize().height;
			if (apply) row.setBounds(0, y, width, h);
			y += h + Theme.SPACE;
		}
		return y;
	}
}
