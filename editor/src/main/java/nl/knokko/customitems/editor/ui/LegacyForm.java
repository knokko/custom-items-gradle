package nl.knokko.customitems.editor.ui;

import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.WrapperComponent;
import nl.knokko.gui.component.image.CheckboxComponent;
import nl.knokko.gui.component.menu.GuiMenu;
import nl.knokko.gui.component.text.ConditionalTextButton;
import nl.knokko.gui.component.text.TextButton;
import nl.knokko.gui.component.text.TextComponent;
import nl.knokko.gui.component.text.TextEditField;
import nl.knokko.gui.component.text.dynamic.DynamicTextButton;
import nl.knokko.gui.component.text.dynamic.DynamicTextComponent;
import nl.knokko.gui.mousecode.MouseCode;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Shows a screen written for the old gui library as a normal Swing form: labels, text fields, check boxes and
 * buttons are mirrored as native widgets, and every interaction is forwarded to the original component, so the
 * original logic (validation, callbacks, navigation) keeps working unchanged. Rows follow the old vertical layout.
 */
public class LegacyForm extends FormPage {

	private final GuiMenu menu;
	private final JPanel rows = new Rows();
	private final List<Runnable> syncs = new ArrayList<>();
	private List<GuiComponent> shownComponents = List.of();
	private final Timer timer = new Timer(120, e -> refresh());

	/** The component of a sub component, without the wrappers that only add behavior around it */
	private static GuiComponent inner(GuiMenu.SubComponent sub) {
		GuiComponent c = sub.getComponent();
		while (c instanceof WrapperComponent<?> wrapper) c = wrapper.getComponent();
		return c;
	}

	private static List<GuiComponent> innerComponents(GuiMenu menu) {
		List<GuiComponent> list = new ArrayList<>();
		for (GuiMenu.SubComponent sub : menu.getComponents()) list.add(inner(sub));
		return list;
	}

	/** True when every component of the menu is of a kind that this form can mirror */
	public static boolean supports(GuiMenu menu) {
		if (menu.getComponents().isEmpty()) return false;
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			if (!(c instanceof DynamicTextComponent || c instanceof TextComponent || c instanceof CheckboxComponent)) return false;
		}
		return true;
	}

	/** "EditItemSimple" becomes "Edit Item Simple" */
	public static String titleOf(Object screen) {
		String name = screen.getClass().getSimpleName();
		return name.isEmpty() ? "Edit" : name.replaceAll("([a-z])([A-Z])", "$1 $2");
	}

	private static boolean isButton(GuiComponent c) {
		return c instanceof DynamicTextButton || c instanceof TextButton;
	}

	/** Back, Cancel and help buttons are shown in the page header instead of between the form rows */
	private static boolean isHeaderButton(GuiComponent c) {
		if (!isButton(c)) return false;
		String t = textOf(c).toLowerCase();
		return t.equals("?") || t.equals("back") || t.equals("cancel") || isMainAction(t);
	}

	private static boolean isLabel(GuiComponent c) {
		return !isButton(c) && !(c instanceof TextEditField) && !(c instanceof CheckboxComponent);
	}

	private static boolean isMainAction(String lowerText) {
		for (String start : new String[] {"save", "apply", "create", "confirm", "done", "continue"}) {
			if (lowerText.startsWith(start)) return true;
		}
		return false;
	}

	private static JComponent headerButtons(GuiMenu menu) {
		JPanel panel = new JPanel(new WrapLayout(FlowLayout.RIGHT, Theme.SPACE_SM, 0));
		panel.setOpaque(false);
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			if (isHeaderButton(c)) {
				String text = textOf(c);
				boolean help = text.equals("?");
				panel.add(new KButton(help ? "Help" : text, help ? Icon.HELP : text.equalsIgnoreCase("back") ? Icon.BACK : null,
						isMainAction(text.toLowerCase()) ? KButton.Kind.PRIMARY : KButton.Kind.GHOST,
						() -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
			}
		}
		return panel;
	}

	public LegacyForm(GuiMenu menu) {
		super(titleOf(menu), "", headerButtons(menu));
		this.menu = menu;
		content().add(rows, BorderLayout.CENTER);
		rebuild();
	}

	@Override
	public void addNotify() {
		super.addNotify();
		timer.start();
	}

	@Override
	public void removeNotify() {
		timer.stop();
		super.removeNotify();
	}

	private void refresh() {
		if (!isShowing()) return;
		if (!innerComponents(menu).equals(shownComponents)) rebuild();
		else syncs.forEach(Runnable::run);
	}

	private void rebuild() {
		rows.removeAll();
		syncs.clear();
		shownComponents = innerComponents(menu);

		List<GuiMenu.SubComponent> subs = new ArrayList<>(menu.getComponents());
		subs.removeIf(sub -> isHeaderButton(inner(sub)));
		if (subs.size() >= 4 && subs.stream().allMatch(sub -> isButton(inner(sub)))) {
			buildChoiceGrid(subs);
			return;
		}
		subs.sort((a, b) -> Float.compare(b.getMinY() + b.getMaxY(), a.getMinY() + a.getMaxY()));
		List<List<GuiMenu.SubComponent>> lines = new ArrayList<>();
		float lineMin = 0, lineMax = 0;
		for (GuiMenu.SubComponent sub : subs) {
			float center = (sub.getMinY() + sub.getMaxY()) / 2;
			if (lines.isEmpty() || center > lineMax || center < lineMin) {
				lines.add(new ArrayList<>());
				lineMin = sub.getMinY();
				lineMax = sub.getMaxY();
			}
			lines.get(lines.size() - 1).add(sub);
		}

		// A line of the old layout may hold several columns; split it where there is a wide horizontal gap, and show
		// the first column of all lines first, then the second column, and so on
		List<List<List<GuiMenu.SubComponent>>> columns = new ArrayList<>();
		for (List<GuiMenu.SubComponent> line : lines) {
			line.sort((a, b) -> Float.compare(a.getMinX(), b.getMinX()));
			int column = 0;
			List<GuiMenu.SubComponent> segment = new ArrayList<>();
			for (int i = 0; i < line.size(); i++) {
				// a label always stays with the widget that follows it
				if (i > 0 && !isLabel(inner(line.get(i - 1))) && line.get(i).getMinX() - line.get(i - 1).getMaxX() > 0.05f) {
					while (columns.size() <= column) columns.add(new ArrayList<>());
					columns.get(column++).add(segment);
					segment = new ArrayList<>();
				}
				segment.add(line.get(i));
			}
			while (columns.size() <= column) columns.add(new ArrayList<>());
			columns.get(column).add(segment);
		}
		List<List<GuiMenu.SubComponent>> segments = new ArrayList<>();
		columns.forEach(segments::addAll);
		buildSections(segments);
	}

	/** Groups the controls in sections: properties (label + control), tiles for sub screens, and plain actions */
	private void buildSections(List<List<GuiMenu.SubComponent>> segments) {
		JPanel properties = new Rows(), actions = new Rows();
		ResponsiveGrid tiles = new ResponsiveGrid();
		List<String> notes = new ArrayList<>();
		int propertyCount = 0, actionCount = 0;
		JPanel actionRow = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		actionRow.setOpaque(false);

		for (List<GuiMenu.SubComponent> segment : segments) {
			String pendingLabel = null;
			for (int i = 0; i < segment.size(); i++) {
				GuiMenu.SubComponent sub = segment.get(i);
				GuiComponent c = inner(sub);
				if (isLabel(c)) {
					if (pendingLabel != null) notes.add(pendingLabel);
					pendingLabel = textOf(c);
					continue;
				}
				String label = pendingLabel;
				pendingLabel = null;
				// in the old layout, the text of a check box is to its right
				if (c instanceof CheckboxComponent && label == null && i + 1 < segment.size() && isLabel(inner(segment.get(i + 1)))) {
					label = textOf(inner(segment.get(++i)));
				}
				if (isButton(c) && textOf(c).endsWith("...") && !textOf(c).equals("Load texture...")) {
					String title = label != null ? label.replaceAll(":\\s*$", "") : textOf(c).replaceAll("\\.\\.\\.$", "");
					tiles.add(new Card(title, "Edit...", () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
				} else if (label != null) {
					JPanel row = new JPanel(new BorderLayout(Theme.SPACE, 0));
					row.setOpaque(false);
					JLabel name = new JLabel(label.replaceAll(":\\s*$", ""));
					name.setFont(Theme.body(13f));
					name.setForeground(Theme.TEXT_MUTED);
					name.setPreferredSize(new Dimension(220, 34));
					JPanel holder = new JPanel(new GridBagLayout()); // centers the control vertically
					holder.setOpaque(false);
					GridBagConstraints west = new GridBagConstraints();
					west.anchor = GridBagConstraints.WEST;
					west.weightx = 1;
					holder.add(widget(sub), west);
					row.add(name, BorderLayout.WEST);
					row.add(holder, BorderLayout.CENTER);
					row.setPreferredSize(new Dimension(100, 38));
					properties.add(row);
					propertyCount++;
				} else {
					actionRow.add(widget(sub));
					actionCount++;
				}
			}
			if (pendingLabel != null) notes.add(pendingLabel);
		}
		if (actionCount > 0) actions.add(actionRow);

		if (!notes.isEmpty()) {
			JLabel note = new JLabel("<html>" + String.join("<br>", notes) + "</html>");
			note.setFont(Theme.body(12f));
			note.setForeground(Theme.TEXT_MUTED);
			note.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
			rows.add(note);
		}
		if (propertyCount > 0) rows.add(new Section("General", properties));
		if (tiles.getComponentCount() > 0) {
			JPanel holder = new Rows();
			holder.add(tiles);
			rows.add(new Section("Configuration", holder));
		}
		if (actionCount > 0) rows.add(new Section("Actions", actions));
		rows.revalidate();
		rows.repaint();
	}

	/** A screen that only offers choices: a responsive grid of cards, in alphabetical order */
	private void buildChoiceGrid(List<GuiMenu.SubComponent> subs) {
		subs.sort((a, b) -> textOf(inner(a)).compareToIgnoreCase(textOf(inner(b))));
		ResponsiveGrid grid = new ResponsiveGrid();
		for (GuiMenu.SubComponent sub : subs) {
			GuiComponent c = inner(sub);
			grid.add(new Card(textOf(c), () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
		}
		rows.add(grid);
		rows.revalidate();
		rows.repaint();
	}

	private JComponent widget(GuiMenu.SubComponent sub) {
		GuiComponent c = inner(sub);
		if (c instanceof TextEditField field) return textField(field, sub);
		if (c instanceof CheckboxComponent box) return checkBox(box, "");
		if (c instanceof DynamicTextButton || c instanceof TextButton) return button(c);
		return label(c);
	}

	private static String textOf(GuiComponent c) {
		return c instanceof DynamicTextComponent d ? d.getText() : ((TextComponent) c).getText();
	}

	private JComponent label(GuiComponent c) {
		JLabel label = new JLabel(textOf(c));
		label.setFont(Theme.body(13f));
		label.setForeground(Theme.TEXT);
		label.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		syncs.add(() -> { if (!label.getText().equals(textOf(c))) label.setText(textOf(c)); });
		return label;
	}

	private JComponent button(GuiComponent c) {
		String text = textOf(c);
		KButton button = new KButton(text, kindOf(text), () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT));
		syncs.add(() -> {
			String current = textOf(c);
			if (!button.getText().equals(current)) { button.setText(current); button.revalidate(); }
			boolean enabled = !(c instanceof ConditionalTextButton conditional) || conditional.isEnabled();
			if (button.isEnabled() != enabled) button.setEnabled(enabled);
		});
		return button;
	}

	private static KButton.Kind kindOf(String text) {
		String t = text.toLowerCase();
		if (t.equals("?") || t.startsWith("back") || t.startsWith("cancel") || t.startsWith("quit")) return KButton.Kind.GHOST;
		if (t.startsWith("delete") || t.startsWith("remove")) return KButton.Kind.DANGER;
		return KButton.Kind.SECONDARY;
	}

	private JComponent textField(TextEditField field, GuiMenu.SubComponent sub) {
		JTextField input = new JTextField(field.getText());
		int width = Math.max(90, Math.min(380, Math.round((sub.getMaxX() - sub.getMinX()) * 1100)));
		input.setPreferredSize(new Dimension(width, 34));
		boolean[] updating = {false};
		Runnable mark = () -> input.putClientProperty("JComponent.outline", field.hasValidValue() ? null : "error");
		mark.run();
		input.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			private void changed() {
				if (updating[0] || input.getText().equals(field.getText())) return;
				field.setText(input.getText());
				mark.run();
			}
			@Override public void insertUpdate(javax.swing.event.DocumentEvent e) { changed(); }
			@Override public void removeUpdate(javax.swing.event.DocumentEvent e) { changed(); }
			@Override public void changedUpdate(javax.swing.event.DocumentEvent e) { changed(); }
		});
		syncs.add(() -> {
			if (!input.hasFocus() && !input.getText().equals(field.getText())) {
				updating[0] = true;
				input.setText(field.getText());
				updating[0] = false;
				mark.run();
			}
		});
		return input;
	}

	private JComponent checkBox(CheckboxComponent box, String text) {
		JCheckBox check = new JCheckBox(text, box.isChecked());
		check.setFont(Theme.body(13f));
		check.setOpaque(false);
		check.addActionListener(e -> {
			if (box.isChecked() != check.isSelected()) box.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT);
		});
		syncs.add(() -> { if (check.isSelected() != box.isChecked()) check.setSelected(box.isChecked()); });
		return check;
	}

	/** Stacks its rows at the full width; each row gets the height it needs at that width (rows may wrap) */
	private static class Rows extends JPanel {
		Rows() {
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
				row.setSize(width, 1);
				int h = row.getPreferredSize().height;
				if (apply) row.setBounds(0, y, width, h);
				y += h + Theme.SPACE_SM;
			}
			return y;
		}
	}

	/** A rounded panel with a title that can be collapsed, like the property panels of design tools */
	private static class Section extends JPanel {
		private static final int HEADER = 44, PAD = 16;
		private final JPanel body;
		private boolean collapsed;

		Section(String title, JPanel body) {
			super(null);
			this.body = body;
			setOpaque(false);
			add(body);
			setCursor(Cursor.getDefaultCursor());
			addMouseListener(new java.awt.event.MouseAdapter() {
				@Override public void mouseClicked(java.awt.event.MouseEvent e) {
					if (e.getY() < HEADER) {
						collapsed = !collapsed;
						body.setVisible(!collapsed);
						revalidate();
						repaint();
					}
				}
			});
			addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
				@Override public void mouseMoved(java.awt.event.MouseEvent e) {
					setCursor(Cursor.getPredefinedCursor(e.getY() < HEADER ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
				}
			});
			this.title = title;
			setLayout(new LayoutManager() {
				@Override public void addLayoutComponent(String name, Component comp) {}
				@Override public void removeLayoutComponent(Component comp) {}
				@Override public Dimension minimumLayoutSize(Container p) { return new Dimension(200, HEADER); }
				@Override public Dimension preferredLayoutSize(Container p) { return new Dimension(200, height(p.getWidth())); }
				@Override public void layoutContainer(Container p) {
					int w = p.getWidth() - 2 * PAD;
					body.setBounds(PAD, HEADER, w, bodyHeight(w));
				}
			});
		}

		private final String title;

		private int bodyHeight(int width) {
			if (collapsed) return 0;
			body.setSize(Math.max(100, width), 1);
			return body.getPreferredSize().height;
		}

		private int height(int width) {
			return HEADER + (collapsed ? 0 : bodyHeight(width - 2 * PAD) + PAD);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = Theme.smooth(g);
			int w = getWidth(), h = getHeight();
			g2.setColor(Theme.SURFACE);
			g2.fillRoundRect(0, 0, w, h, Theme.RADIUS * 2, Theme.RADIUS * 2);
			g2.setColor(Theme.BORDER);
			g2.drawRoundRect(0, 0, w - 1, h - 1, Theme.RADIUS * 2, Theme.RADIUS * 2);
			g2.setColor(Theme.TEXT);
			g2.setFont(Theme.title(14f));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(title, PAD, (HEADER - fm.getHeight()) / 2 + fm.getAscent());
			// chevron
			g2.setColor(Theme.TEXT_MUTED);
			g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			int cx = w - PAD - 6, cy = HEADER / 2;
			if (collapsed) { g2.drawLine(cx - 3, cy - 5, cx + 3, cy); g2.drawLine(cx + 3, cy, cx - 3, cy + 5); }
			else { g2.drawLine(cx - 5, cy - 3, cx, cy + 3); g2.drawLine(cx, cy + 3, cx + 5, cy - 3); }
			g2.dispose();
		}
	}
}
