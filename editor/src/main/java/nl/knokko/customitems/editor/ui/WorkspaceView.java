package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Overview of an open project: title, main actions and one card per content category. */
public class WorkspaceView extends JPanel {

	public WorkspaceView(String projectName, List<Workspace.Category> categories, Runnable save, Runnable export) {
		setLayout(new BorderLayout());
		setBackground(Theme.BG);

		JLabel title = new JLabel(projectName);
		title.setFont(Theme.title(24f));
		title.setForeground(Theme.TEXT);
		JLabel sub = new JLabel("Choose what you want to edit in this item set.");
		sub.setFont(Theme.body(13f));
		sub.setForeground(Theme.TEXT_MUTED);
		JPanel texts = new JPanel(new GridLayout(2, 1, 0, 4));
		texts.setOpaque(false);
		texts.add(title);
		texts.add(sub);

		JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SPACE_SM, 0));
		actions.setOpaque(false);
		actions.add(new KButton("Save", Icon.SAVE, KButton.Kind.SECONDARY, save));
		actions.add(new KButton("Export", Icon.EXPORT, KButton.Kind.PRIMARY, export));

		JPanel head = new JPanel(new BorderLayout(Theme.SPACE, 0));
		head.setOpaque(false);
		head.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));
		head.add(texts, BorderLayout.CENTER);
		head.add(actions, BorderLayout.EAST);

		ResponsiveGrid grid = new ResponsiveGrid();
		String group = null;
		for (Workspace.Category c : categories) {
			if (!c.group().equals(group)) {
				group = c.group();
				grid.add(ResponsiveGrid.heading(label(group)));
			}
			grid.add(Card.withSprite(c.icon(), c.label(), c.summary(), c.open()));
		}

		JPanel page = new JPanel(new BorderLayout());
		page.setOpaque(false);
		page.setBorder(BorderFactory.createEmptyBorder(32, 36, 24, 36));
		page.add(head, BorderLayout.NORTH);
		page.add(grid, BorderLayout.CENTER);

		JPanel holder = new JPanel(new BorderLayout());
		holder.setOpaque(false);
		holder.add(page, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(new FollowWidth(holder));
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.BG);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(scroll, BorderLayout.CENTER);
	}

	private static JLabel label(String text) {
		JLabel l = new JLabel(text.toUpperCase());
		l.setFont(Theme.bodyBold(11f));
		l.setForeground(Theme.TEXT_MUTED);
		return l;
	}

	/** Makes the page follow the viewport width, so the card grid can reflow */
	static class FollowWidth extends JPanel implements Scrollable {
		FollowWidth(JComponent child) {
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
