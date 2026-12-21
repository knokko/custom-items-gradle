package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.collection.DedicatedCollectionEdit;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Native replacement for the old list screens: header with back button and actions, a search field with sorting, and
 * a responsive grid of cards.
 */
public class CollectionView extends JPanel {

	private final List<DedicatedCollectionEdit.Entry> entries;
	private final JTextField search = new JTextField();
	private final KButton sort;
	private final ResponsiveGrid grid = new ResponsiveGrid();
	private final JLabel count = new JLabel();
	private final JLabel empty = new JLabel("", SwingConstants.CENTER);
	private final Consumer<String> showError;
	private boolean descending;

	public CollectionView(String title, DedicatedCollectionEdit<?, ?> menu, Consumer<String> showError) {
		this.showError = showError;
		this.entries = new ArrayList<>(menu.entries());
		setLayout(new BorderLayout());
		setBackground(Theme.BG);

		// header: back + title on the left, actions on the right
		KButton back = new KButton("Back", Icon.BACK, KButton.Kind.GHOST, menu::goBack);
		JLabel heading = new JLabel(title);
		heading.setFont(Theme.title(24f));
		heading.setForeground(Theme.TEXT);
		count.setFont(Theme.body(13f));
		count.setForeground(Theme.TEXT_MUTED);
		JPanel texts = new JPanel(new GridLayout(2, 1, 0, 4));
		texts.setOpaque(false);
		texts.add(heading);
		texts.add(count);

		JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		actions.setOpaque(false);
		actions.setBorder(BorderFactory.createEmptyBorder(0, -Theme.SPACE_SM, 0, 0));
		for (DedicatedCollectionEdit.Action a : menu.extraActions()) {
			if (a.label().equals("?")) {
				actions.add(new KButton("Help", Icon.HELP, KButton.Kind.GHOST, a.run()));
				continue;
			}
			String lower = a.label().toLowerCase(Locale.ROOT);
			boolean primary = lower.startsWith("create") || lower.startsWith("new") || lower.startsWith("add") || lower.startsWith("load texture");
			actions.add(new KButton(a.label(), primary ? Icon.PLUS : null,
					primary ? KButton.Kind.PRIMARY : KButton.Kind.SECONDARY, a.run()));
		}

		JPanel top = new JPanel(new BorderLayout(0, Theme.SPACE));
		top.setOpaque(false);
		JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		backRow.setOpaque(false);
		backRow.add(back);
		top.add(backRow, BorderLayout.NORTH);
		top.add(texts, BorderLayout.CENTER);
		top.add(actions, BorderLayout.SOUTH);

		// toolbar: search + sort
		search.putClientProperty("JTextField.placeholderText", "Search...");
		search.putClientProperty("JTextField.showClearButton", true);
		search.setPreferredSize(new Dimension(260, 34));
		search.getDocument().addDocumentListener(new DocumentListener() {
			@Override public void insertUpdate(DocumentEvent e) { rebuild(); }
			@Override public void removeUpdate(DocumentEvent e) { rebuild(); }
			@Override public void changedUpdate(DocumentEvent e) { rebuild(); }
		});
		sort = new KButton("Sort: A-Z", KButton.Kind.SECONDARY, () -> {
			descending = !descending;
			((KButton) getSortButton()).setText(descending ? "Sort: Z-A" : "Sort: A-Z");
			rebuild();
		});
		JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		toolbar.setOpaque(false);
		toolbar.add(search);
		toolbar.add(sort);
		toolbar.setBorder(BorderFactory.createEmptyBorder(Theme.SPACE_LG, -Theme.SPACE_SM, Theme.SPACE_LG, 0));

		empty.setFont(Theme.body(13f));
		empty.setForeground(Theme.TEXT_MUTED);
		empty.setBorder(BorderFactory.createEmptyBorder(48, 0, 0, 0));

		JPanel body = new JPanel(new BorderLayout());
		body.setOpaque(false);
		body.add(toolbar, BorderLayout.NORTH);
		JPanel gridHolder = new JPanel(new BorderLayout());
		gridHolder.setOpaque(false);
		gridHolder.add(grid, BorderLayout.CENTER);
		gridHolder.add(empty, BorderLayout.SOUTH);
		body.add(gridHolder, BorderLayout.CENTER);

		JPanel page = new JPanel(new BorderLayout());
		page.setOpaque(false);
		page.setBorder(BorderFactory.createEmptyBorder(24, 36, 24, 36));
		page.add(top, BorderLayout.NORTH);
		page.add(body, BorderLayout.CENTER);

		JPanel holder = new JPanel(new BorderLayout());
		holder.setOpaque(false);
		holder.add(page, BorderLayout.NORTH);

		JScrollPane scroll = new JScrollPane(new WorkspaceView.FollowWidth(holder));
		scroll.setBorder(null);
		scroll.getViewport().setBackground(Theme.BG);
		scroll.getVerticalScrollBar().setUnitIncrement(24);
		add(scroll, BorderLayout.CENTER);

		rebuild();
	}

	private Component getSortButton() {
		return sort;
	}

	private void rebuild() {
		String query = search.getText().toLowerCase(Locale.ROOT).trim();
		List<DedicatedCollectionEdit.Entry> shown = new ArrayList<>();
		for (DedicatedCollectionEdit.Entry e : entries) {
			if (e.label().toLowerCase(Locale.ROOT).contains(query)) shown.add(e);
		}
		Comparator<DedicatedCollectionEdit.Entry> byName = Comparator.comparing(e -> e.label().toLowerCase(Locale.ROOT));
		shown.sort(descending ? byName.reversed() : byName);

		grid.removeAll();
		for (DedicatedCollectionEdit.Entry e : shown) {
			grid.add(new EntryCard(e, () -> {
				String error = e.copy().get();
				if (error != null) showError.accept(error);
			}, e.delete()));
		}
		count.setText(query.isEmpty() ? entries.size() + (entries.size() == 1 ? " entry" : " entries")
				: shown.size() + " of " + entries.size() + " entries");
		empty.setText(shown.isEmpty() ? (entries.isEmpty() ? "Nothing here yet. Use the buttons above to add something."
				: "No entry matches your search.") : "");
		grid.revalidate();
		grid.repaint();
	}
}
