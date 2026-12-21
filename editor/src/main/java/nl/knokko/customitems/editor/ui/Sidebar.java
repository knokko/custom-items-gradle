package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Left navigation bar: brand header, grouped entries and a footer. Collapses to an icon rail on narrow windows. */
public class Sidebar extends JPanel {

	public static final int WIDTH = 224, COMPACT_WIDTH = 56;

	private final List<NavButton> items = new ArrayList<>();
	private final List<JLabel> sections = new ArrayList<>();
	private final JComponent brand;
	private final JPanel body = new JPanel(), footer = new JPanel();
	private boolean compact;

	public Sidebar() {
		setLayout(new BorderLayout());
		setBackground(Theme.SIDEBAR);
		setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));
		brand = brand();
		for (JPanel p : new JPanel[] {body, footer}) {
			p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
			p.setOpaque(false);
		}
		// the entries scroll when there are many of them; the footer (project actions) stays in view
		JScrollPane scroll = new JScrollPane(body, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.setBorder(null);
		scroll.setOpaque(false);
		scroll.getViewport().setOpaque(false);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(brand, BorderLayout.NORTH);
		add(scroll, BorderLayout.CENTER);
		add(footer, BorderLayout.SOUTH);
		footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
		applyWidth();
	}

	/** Adds an entry to the bottom part, which stays visible when the other entries scroll */
	public NavButton addFooterItem(Icon icon, String label, Runnable action) {
		NavButton b = new NavButton(icon, label, action);
		b.setAlignmentX(Component.LEFT_ALIGNMENT);
		items.add(b);
		footer.add(b);
		return b;
	}

	public void addFooterSection(String title) {
		JLabel l = section(title);
		footer.add(l);
	}

	private JComponent brand() {
		JPanel p = new JPanel() {
			@Override protected void paintComponent(Graphics g) {
				Graphics2D g2 = Theme.smooth(g);
				int x = compact ? (getWidth() - 28) / 2 : 16;
				g2.setColor(Theme.ACCENT);
				g2.fillRoundRect(x, 16, 28, 28, 8, 8);
				Icon.ITEM.paint(g2, x + 5, 21, 18, Color.WHITE);
				if (!compact) {
					g2.setColor(Theme.TEXT);
					g2.setFont(Theme.title(15f));
					g2.drawString("KCI Editor", x + 38, 28);
					g2.setColor(Theme.TEXT_MUTED);
					g2.setFont(Theme.body(11f));
					g2.drawString("Custom Items", x + 38, 42);
				}
				g2.dispose();
			}
		};
		p.setOpaque(false);
		p.setPreferredSize(new Dimension(WIDTH, 60));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;
	}

	/** A non-uppercased muted line, for instance the name of the open project */
	public void addCaption(String text) {
		JLabel l = new JLabel(text);
		l.setFont(Theme.bodyBold(12f));
		l.setForeground(Theme.TEXT_MUTED);
		l.setBorder(BorderFactory.createEmptyBorder(8, 20, 4, 8));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
		l.setToolTipText(text);
		sections.add(l);
		body.add(l);
	}

	public void addSection(String title) {
		body.add(section(title));
	}

	private JLabel section(String title) {
		JLabel l = new JLabel(title.toUpperCase());
		l.setFont(Theme.bodyBold(10.5f));
		l.setForeground(Theme.TEXT_DISABLED);
		l.setBorder(BorderFactory.createEmptyBorder(16, 20, 6, 0));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
		sections.add(l);
		return l;
	}

	public NavButton addItem(Icon icon, String label, Runnable action) {
		NavButton b = new NavButton(icon, label, action);
		b.setAlignmentX(Component.LEFT_ALIGNMENT);
		items.add(b);
		body.add(b);
		return b;
	}

	/** Marks the given entry (or none, when null) as the selected one of this sidebar */
	public void selectOnly(NavButton selected) {
		for (NavButton b : items) b.setSelected(b == selected);
	}

	public void addFiller() {}

	public boolean isCompact() {
		return compact;
	}

	public void setCompact(boolean compact) {
		if (this.compact == compact) return;
		this.compact = compact;
		for (NavButton b : items) b.setCompact(compact);
		for (JLabel l : sections) l.setVisible(!compact);
		applyWidth();
		brand.repaint();
	}

	private void applyWidth() {
		int w = compact ? COMPACT_WIDTH : WIDTH;
		setPreferredSize(new Dimension(w, 100));
		revalidate();
	}
}
