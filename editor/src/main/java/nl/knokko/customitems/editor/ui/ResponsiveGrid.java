package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Vertical layout of full-width headings (components flagged with {@link #heading}) and card grids that reflow: the
 * number of columns follows the available width, so the content adapts to any window size.
 */
public class ResponsiveGrid extends JPanel implements Scrollable {

	private static final String HEADING = "responsive-grid-heading";
	private static final int HEADING_HEIGHT = 26, GAP = Theme.SPACE, SECTION_GAP = Theme.SPACE_LG;

	/** Flags a component as a full-width heading */
	public static <T extends JComponent> T heading(T c) {
		c.putClientProperty(HEADING, Boolean.TRUE);
		return c;
	}

	public ResponsiveGrid() {
		super(null);
		setOpaque(false);
		setLayout(new LayoutManager() {
			@Override public void addLayoutComponent(String name, Component comp) {}
			@Override public void removeLayoutComponent(Component comp) {}
			@Override public Dimension preferredLayoutSize(Container p) { return new Dimension(Card.MIN_WIDTH, height(p, Math.max(p.getWidth(), Card.MIN_WIDTH), false)); }
			@Override public Dimension minimumLayoutSize(Container p) { return new Dimension(Card.MIN_WIDTH, 0); }
			@Override public void layoutContainer(Container p) { height(p, p.getWidth(), true); }
		});
	}

	private static boolean isHeading(Component c) {
		return c instanceof JComponent j && j.getClientProperty(HEADING) != null;
	}

	/** Computes (and when place is true, applies) the layout for the given width; returns the needed height */
	private static int height(Container p, int width, boolean place) {
		Insets in = p.getInsets();
		int inner = Math.max(Card.MIN_WIDTH, width - in.left - in.right);
		int cols = Math.max(1, (inner + GAP) / (Card.MIN_WIDTH + GAP));
		int cardW = (inner - (cols - 1) * GAP) / cols;
		int y = in.top, col = 0, cardH = Card.HEIGHT;
		boolean first = true;
		for (Component c : p.getComponents()) {
			if (c.isVisible() && !isHeading(c)) { cardH = c.getPreferredSize().height; break; }
		}
		for (Component c : p.getComponents()) {
			if (!c.isVisible()) continue;
			if (isHeading(c)) {
				if (col != 0) { y += cardH + GAP; col = 0; }
				if (!first) y += SECTION_GAP - GAP;
				if (place) c.setBounds(in.left, y, inner, HEADING_HEIGHT);
				y += HEADING_HEIGHT + 4;
			} else {
				if (place) c.setBounds(in.left + col * (cardW + GAP), y, cardW, cardH);
				if (++col == cols) { col = 0; y += cardH + GAP; }
			}
			first = false;
		}
		if (col != 0) y += cardH + GAP;
		return y + in.bottom;
	}

	@Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
	@Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
	@Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
	@Override public boolean getScrollableTracksViewportWidth() { return true; }
	@Override public boolean getScrollableTracksViewportHeight() { return false; }
}
