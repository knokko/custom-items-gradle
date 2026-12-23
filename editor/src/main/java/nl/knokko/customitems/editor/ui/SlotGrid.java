package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.container.SlotCell;
import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.menu.GuiMenu;
import nl.knokko.gui.component.text.dynamic.DynamicTextButton;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * The slots of a container (or of one of its recipes) as a grid of clickable cells, with the row buttons of the old
 * layout (move up/down, insert, remove) next to their row.
 */
class SlotGrid extends JPanel {

	/** True when the menu holds slot cells */
	static boolean isSlotGrid(GuiMenu menu) {
		for (GuiMenu.SubComponent sub : LegacyForm.visibleSubs(menu)) {
			if (LegacyForm.inner(sub) instanceof SlotCell) return true;
		}
		return false;
	}

	SlotGrid(GuiMenu menu, FormWidgets widgets, List<Runnable> syncs) {
		super(new BorderLayout(0, Theme.SPACE_SM));
		setOpaque(false);

		List<GuiMenu.SubComponent> cells = new ArrayList<>(), others = new ArrayList<>();
		for (GuiMenu.SubComponent sub : LegacyForm.visibleSubs(menu)) {
			(LegacyForm.inner(sub) instanceof SlotCell ? cells : others).add(sub);
		}
		List<List<GuiMenu.SubComponent>> lines = LegacyForm.lineGroups(cells);
		List<List<DynamicTextButton>> rowButtons = assignRowButtons(others, lines.size());

		JPanel grid = new JPanel(new GridBagLayout());
		grid.setOpaque(false);
		GridBagConstraints at = new GridBagConstraints();
		at.insets = new Insets(2, 2, 2, 2);
		at.fill = GridBagConstraints.BOTH;
		for (int row = 0; row < lines.size(); row++) {
			at.gridy = row;
			int column = 0;
			for (GuiMenu.SubComponent sub : lines.get(row)) {
				at.gridx = column++;
				grid.add(new Cell((SlotCell) LegacyForm.inner(sub), syncs), at);
			}
			if (row < rowButtons.size()) {
				at.gridx = column;
				grid.add(rowTools(rowButtons.get(row)), at);
			}
		}
		JPanel gridHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		gridHolder.setOpaque(false);
		gridHolder.add(grid);

		JPanel body = new FormRows();
		body.add(gridHolder);
		JPanel extra = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		extra.setOpaque(false);
		// buttons that belong to no row (like the one that adds a row)
		for (GuiMenu.SubComponent sub : others) {
			if (LegacyForm.inner(sub) instanceof DynamicTextButton b && !usedByRow(b, rowButtons)) {
				String text = FormWidgets.textOf(b);
				extra.add(new KButton(text.equals("+") ? "Add row" : text, Icon.PLUS, KButton.Kind.SECONDARY, b::trigger));
			}
		}
		if (extra.getComponentCount() > 0) body.add(extra);
		JLabel hint = new JLabel("Click a slot to change what it does. Right-click a slot to copy or paste it.");
		hint.setFont(Theme.body(12f));
		hint.setForeground(Theme.TEXT_MUTED);
		hint.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
		boolean layout = cells.stream().anyMatch(sub -> ((SlotCell) LegacyForm.inner(sub)).canCopy());
		if (layout) body.add(hint);
		else if (cells.stream().noneMatch(sub -> ((SlotCell) LegacyForm.inner(sub)).isEditable())) {
			hint.setText("This container has no input or output slots yet: add them in the inventory layout of the container.");
			body.add(hint);
		} else {
			hint.setText("Click an input or output slot to choose what this recipe needs or gives.");
			body.add(hint);
		}
		add(new FormSection(layout ? "Inventory layout" : "Recipe slots", body, true), BorderLayout.CENTER);
	}

	private static boolean usedByRow(DynamicTextButton button, List<List<DynamicTextButton>> rows) {
		for (List<DynamicTextButton> row : rows) if (row.contains(button)) return true;
		return false;
	}

	/** The row buttons come in the order: up, down, remove ("X"), insert ("+") for every row, then one last "+" */
	private static List<List<DynamicTextButton>> assignRowButtons(List<GuiMenu.SubComponent> others, int rowCount) {
		List<List<DynamicTextButton>> rows = new ArrayList<>();
		List<DynamicTextButton> pending = new ArrayList<>();
		boolean sawRemove = false;
		for (GuiMenu.SubComponent sub : others) {
			GuiComponent c = LegacyForm.inner(sub);
			if (!(c instanceof DynamicTextButton b)) continue;
			String text = FormWidgets.textOf(b);
			boolean isPlus = text.equals("+");
			if (isPlus && sawRemove && rows.size() <= rowCount) {
				rows.get(rows.size() - 1).add(b); // the insert button of the row that was just completed
				sawRemove = false;
				continue;
			}
			if (text.equals("X")) {
				pending.add(b);
				rows.add(pending);
				pending = new ArrayList<>();
				sawRemove = true;
			} else if (text.equals("/\\") || text.equals("\\/")) {
				pending.add(b);
				sawRemove = false;
			}
		}
		return rows.size() <= rowCount ? rows : rows.subList(0, rowCount);
	}

	/** The row buttons of the old layout, gathered in one small menu per row to leave the room to the slots */
	private static JComponent rowTools(List<DynamicTextButton> buttons) {
		KButton more = new KButton("Row", KButton.Kind.GHOST, null);
		more.setFont(Theme.body(11f));
		more.setPreferredSize(new Dimension(52, 28));
		more.setToolTipText("Move, insert or remove this row");
		more.addActionListener(e -> {
			JPopupMenu menu = new JPopupMenu();
			for (DynamicTextButton b : buttons) {
				String text = switch (FormWidgets.textOf(b)) {
					case "/\\" -> "Move row up";
					case "\\/" -> "Move row down";
					case "X" -> "Remove row";
					default -> "Insert row";
				};
				JMenuItem item = new JMenuItem(text);
				item.addActionListener(a -> b.trigger());
				menu.add(item);
			}
			menu.show(more, 0, more.getHeight());
		});
		return more;
	}

	/** One slot: its kind on top, its details below */
	private static class Cell extends JComponent {
		private final SlotCell slot;
		private final Hover hover = new Hover(this);

		Cell(SlotCell slot, List<Runnable> syncs) {
			this.slot = slot;
			setPreferredSize(new Dimension(88, 56));
			if (slot.isEditable()) setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			String[] last = { slot.cellTitle() + "\n" + slot.cellDetail() };
			syncs.add(() -> {
				String now = slot.cellTitle() + "\n" + slot.cellDetail();
				if (!now.equals(last[0])) { last[0] = now; repaint(); }
			});
			addMouseListener(new MouseAdapter() {
				@Override public void mouseReleased(MouseEvent e) {
					if (!slot.isEditable() || !contains(e.getPoint())) return;
					if (SwingUtilities.isRightMouseButton(e)) {
						if (slot.canCopy()) popup(e);
					} else if (SwingUtilities.isLeftMouseButton(e)) {
						slot.open();
					}
				}
			});
		}

		private void popup(MouseEvent e) {
			JPopupMenu menu = new JPopupMenu();
			JMenuItem copy = new JMenuItem("Copy slot");
			copy.addActionListener(a -> slot.copy());
			JMenuItem paste = new JMenuItem("Paste slot");
			paste.addActionListener(a -> { slot.paste(); repaint(); });
			menu.add(copy);
			menu.add(paste);
			menu.show(this, e.getX(), e.getY());
		}

		@Override
		protected void paintComponent(Graphics g0) {
			Graphics2D g = (Graphics2D) g0.create();
			g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
			String title = slot.cellTitle(), detail = slot.cellDetail();
			boolean filler = !slot.isEditable();
			boolean empty = title.equals("empty") || filler;
			float h = slot.isEditable() ? hover.hover() : 0f;
			g.setColor(filler ? Theme.BG : Theme.mix(Theme.SURFACE, Theme.SURFACE_HOVER, h));
			g.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.RADIUS, Theme.RADIUS);
			g.setColor(Theme.mix(Theme.BORDER, Theme.ACCENT, h));
			g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, Theme.RADIUS, Theme.RADIUS);
			if (!empty) {
				g.setColor(accentOf(title));
				g.fillRoundRect(0, 6, 3, getHeight() - 12, 3, 3);
			}
			g.setFont(Theme.bodyBold(12f));
			g.setColor(empty ? Theme.TEXT_DISABLED : Theme.TEXT);
			g.drawString(ellipsize(g, title, getWidth() - 16), 8, 23);
			g.setFont(Theme.body(11f));
			g.setColor(Theme.TEXT_MUTED);
			g.drawString(ellipsize(g, detail, getWidth() - 16), 8, 42);
			g.dispose();
		}

		private static Color accentOf(String title) {
			if (title.startsWith("input") || title.startsWith("fuel")) return Theme.ACCENT;
			if (title.startsWith("output") || title.startsWith("manual")) return Theme.SUCCESS;
			if (title.startsWith("storage")) return Theme.WARNING;
			return Theme.TEXT_MUTED;
		}

		private static String ellipsize(Graphics2D g, String text, int width) {
			FontMetrics fm = g.getFontMetrics();
			if (fm.stringWidth(text) <= width) return text;
			while (text.length() > 1 && fm.stringWidth(text + "...") > width) text = text.substring(0, text.length() - 1);
			return text + "...";
		}

		@Override
		public String getToolTipText() { return slot.cellTitle() + " " + slot.cellDetail(); }
	}
}
