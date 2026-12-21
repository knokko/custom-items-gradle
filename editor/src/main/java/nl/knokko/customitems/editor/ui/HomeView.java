package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Welcome screen: the entry actions and help links as a grid of cards that reflows with the window width. */
public class HomeView extends JPanel {

	public HomeView(Runnable create, Runnable edit, Runnable combine, Runnable discord, Runnable copyDiscord, Runnable tutorial) {
		setLayout(new BorderLayout());
		setBackground(Theme.BG);

		JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
		head.setOpaque(false);
		JLabel title = new JLabel("Custom Items Editor");
		title.setFont(Theme.title(24f));
		title.setForeground(Theme.TEXT);
		JLabel sub = new JLabel("Create items, weapons, blocks and recipes for your server.");
		sub.setFont(Theme.body(13f));
		sub.setForeground(Theme.TEXT_MUTED);
		head.add(title);
		head.add(sub);
		head.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

		ResponsiveGrid grid = new ResponsiveGrid();
		grid.add(ResponsiveGrid.heading(sectionLabel("Get started")));
		grid.add(new Card(Icon.PLUS, "New item set", "Start a fresh project from scratch", create));
		grid.add(new Card(Icon.FOLDER, "Edit item set", "Open and modify an existing project", edit));
		grid.add(new Card(Icon.MERGE, "Combine item sets", "Merge several projects into one", combine));
		grid.add(ResponsiveGrid.heading(sectionLabel("Help")));
		grid.add(new Card(Icon.LINK, "Discord server", "Open the invite link and ask questions", discord));
		grid.add(new Card(Icon.EXPORT, "Copy invite link", "Copy the Discord invite to the clipboard", copyDiscord));
		grid.add(new Card(Icon.TEXTURE, "Tutorial", "Read the basic tools tutorial online", tutorial));

		JPanel page = new JPanel(new BorderLayout());
		page.setOpaque(false);
		page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
		page.add(head, BorderLayout.NORTH);
		page.add(grid, BorderLayout.CENTER);

		JPanel pageHolder = new JPanel(new BorderLayout()) {
			@Override public Dimension getPreferredSize() {
				return new Dimension(Card.MIN_WIDTH, super.getPreferredSize().height);
			}
		};
		pageHolder.setOpaque(false);
		pageHolder.add(page, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(new ScrollableHolder(pageHolder));
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.BG);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(scroll, BorderLayout.CENTER);
	}

	private static JLabel sectionLabel(String text) {
		JLabel l = new JLabel(text.toUpperCase());
		l.setFont(Theme.bodyBold(11f));
		l.setForeground(Theme.TEXT_MUTED);
		return l;
	}

	/** Makes the page follow the viewport width, so the card grid can reflow */
	private static class ScrollableHolder extends JPanel implements Scrollable {
		ScrollableHolder(JComponent child) {
			super(new BorderLayout());
			setOpaque(false);
			add(child, BorderLayout.CENTER);
		}
		@Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
		@Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
		@Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
		@Override public boolean getScrollableTracksViewportWidth() { return true; }
		@Override public boolean getScrollableTracksViewportHeight() { return false; }
	}
}
