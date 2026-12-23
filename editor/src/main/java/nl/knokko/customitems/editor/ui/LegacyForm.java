package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.EditProps;
import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.WrapperComponent;
import nl.knokko.customitems.editor.menu.edit.container.SlotCell;
import nl.knokko.gui.component.image.CheckboxComponent;
import nl.knokko.gui.component.menu.GuiMenu;
import nl.knokko.gui.component.image.ImageButton;
import nl.knokko.gui.component.image.SimpleImageComponent;
import nl.knokko.gui.component.simple.ConditionalColorComponent;
import nl.knokko.gui.component.simple.MouseColorComponent;
import nl.knokko.gui.component.simple.SimpleColorComponent;
import nl.knokko.gui.component.text.ConditionalTextButton;
import nl.knokko.gui.component.text.ConditionalTextComponent;
import nl.knokko.gui.component.text.FloatEditField;
import nl.knokko.gui.component.text.IntEditField;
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
	private final JPanel rows = new FormRows();
	private int selectedTab = Integer.getInteger("kci.formTab", 0); // the property is for screenshots
	private final List<Runnable> syncs = new ArrayList<>();
	private final FormWidgets widgets = new FormWidgets(syncs);
	private List<Object> shownComponents = List.of();
	private final ErrorBanner errorBanner = new ErrorBanner();
	private final Timer timer = new Timer(120, e -> refresh());

	/** The component of a sub component, without the wrappers that only add behavior around it */
	static GuiComponent inner(GuiMenu.SubComponent sub) {
		GuiComponent c = sub.getComponent();
		while (c instanceof WrapperComponent<?> wrapper) c = wrapper.getComponent();
		return c;
	}

	/** True when the component is not shown at the moment: an inactive wrapper or a condition that does not hold */
	static boolean hidden(GuiMenu.SubComponent sub) {
		GuiComponent c = sub.getComponent();
		while (c instanceof WrapperComponent<?> wrapper) {
			if (!wrapper.isActive()) return true;
			c = wrapper.getComponent();
		}
		return c instanceof ConditionalTextComponent text && !text.isShown()
				|| c instanceof ConditionalTextButton button && !button.isEnabled();
	}

	/** The components of the menu with their visibility: when it changes, the form has to be built again */
	private static List<Object> innerComponents(GuiMenu menu) {
		List<Object> list = new ArrayList<>();
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			list.add(c);
			list.add(hidden(sub));
			if (c instanceof GuiMenu nested) list.addAll(innerComponents(nested));
		}
		return list;
	}

	/** True when every component of the menu is of a kind that this form can mirror */
	public static boolean supports(GuiMenu menu) {
		if (menu.getComponents().isEmpty()) return false;
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			if (c == null) continue; // an empty wrapper: nothing to show yet
			if (c instanceof GuiMenu nested) {
				if (!nested.getComponents().isEmpty() && !supports(nested)) return false;
				continue;
			}
			if (!(c instanceof DynamicTextComponent || c instanceof TextComponent || c instanceof CheckboxComponent
					|| c instanceof SimpleImageComponent || c instanceof SlotCell || isDecoration(c))) {
				System.err.println("LegacyForm cannot show a component of type " + c.getClass().getName());
				return false;
			}
		}
		return true;
	}

	/** "EditItemSimple" becomes "Edit Item Simple" */
	public static String titleOf(Object screen) {
		String name = screen.getClass().getSimpleName();
		if (name.isEmpty()) return "Edit";
		String trimmed = name.replaceAll("(Collection)?Edit(Menu)?$", "").replaceAll("Menu$", "");
		if (!trimmed.isEmpty()) name = trimmed;
		return name.replaceAll("([a-z])([A-Z])", "$1 $2");
	}

	static boolean isButton(GuiComponent c) {
		return c instanceof DynamicTextButton || c instanceof TextButton;
	}

	/** Back, Cancel and help buttons are shown in the page header instead of between the form rows */
	private static boolean isHeaderButton(GuiComponent c) {
		if (!isButton(c)) return false;
		String t = FormWidgets.textOf(c).toLowerCase();
		return t.equals("?") || t.equals("back") || t.equals("cancel") || isMainAction(t);
	}

	/** Plain colored areas of the old layout (backgrounds, separators): the native form has no use for them */
	private static boolean isDecoration(GuiComponent c) {
		return isErrorLabel(c) || c instanceof SimpleColorComponent || c instanceof ConditionalColorComponent || c instanceof MouseColorComponent;
	}

	/** The red text of the old layout, empty until something is wrong: it is shown as a banner above the form */
	private static boolean isErrorLabel(GuiComponent c) {
		return c instanceof DynamicTextComponent label && label.getProperties() == EditProps.ERROR;
	}

	private static void collectErrors(GuiMenu menu, List<String> out) {
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			if (c instanceof GuiMenu nested) collectErrors(nested, out);
			else if (isErrorLabel(c) && !hidden(sub)) {
				String text = FormWidgets.textOf(c).trim();
				if (!text.isEmpty()) out.add(text);
			}
		}
	}

	private static boolean isLabel(GuiComponent c) {
		return (c instanceof DynamicTextComponent || c instanceof TextComponent)
				&& !isButton(c) && !(c instanceof TextEditField);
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
				String text = FormWidgets.textOf(c);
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
		content().add(errorBanner, BorderLayout.NORTH);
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
		showErrors();
		if (!innerComponents(menu).equals(shownComponents)) rebuild();
		else syncs.forEach(Runnable::run);
	}

	/** Shows what is wrong (a red text in the old layout), and brings it into view when it appears */
	private void showErrors() {
		List<String> errors = new ArrayList<>();
		collectErrors(menu, errors);
		String text = String.join("\n", errors);
		if (text.equals(errorBanner.text())) return;
		errorBanner.show(text);
		revalidate();
		if (!text.isEmpty()) SwingUtilities.invokeLater(() -> errorBanner.scrollRectToVisible(
				new Rectangle(0, -400, errorBanner.getWidth(), errorBanner.getHeight() + 400)));
	}

	private void rebuild() {
		rows.removeAll();
		syncs.clear();
		shownComponents = innerComponents(menu);

		List<GuiMenu.SubComponent> subs = new ArrayList<>(menu.getComponents());
		subs.removeIf(sub -> inner(sub) == null || hidden(sub) || isHeaderButton(inner(sub)) || isDecoration(inner(sub)));
		List<GuiMenu.SubComponent> direct = new ArrayList<>();
		List<GuiMenu> nested = new ArrayList<>();
		for (GuiMenu.SubComponent sub : subs) {
			if (inner(sub) instanceof GuiMenu inside) nested.add(inside); else direct.add(sub);
		}
		if (nested.isEmpty() && direct.size() >= 4 && direct.stream().allMatch(sub -> isButton(inner(sub)))) {
			buildChoiceGrid(direct);
			return;
		}
		// a grid of container slots keeps its shape, below the settings
		List<JComponent> slotGrids = new ArrayList<>();
		for (java.util.Iterator<GuiMenu> it = nested.iterator(); it.hasNext(); ) {
			GuiMenu inside = it.next();
			if (!SlotGrid.isSlotGrid(inside)) continue;
			slotGrids.add(new SlotGrid(inside, widgets, syncs));
			it.remove();
		}
		// a grid of buttons (the crafting grid of a recipe) keeps its shape
		for (java.util.Iterator<GuiMenu> it = nested.iterator(); it.hasNext(); ) {
			GuiMenu inside = it.next();
			if (!isButtonGrid(inside)) continue;
			rows.add(new FormSection("Crafting grid", buttonGrid(inside), true));
			it.remove();
		}
		// menus nested inside this one (settings groups, for instance) are laid out after the direct components
		List<List<GuiMenu.SubComponent>> segments = segmentsOf(direct);
		for (GuiMenu inside : nested) collectNested(inside, segments);
		buildSections(segments);
		for (JComponent grid : slotGrids) rows.add(grid);
	}

	static List<GuiMenu.SubComponent> visibleSubs(GuiMenu menu) {
		List<GuiMenu.SubComponent> subs = new ArrayList<>();
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			if (inner(sub) != null && !hidden(sub) && !isDecoration(inner(sub))) subs.add(sub);
		}
		return subs;
	}

	/** Lines of components that share the same height, from top to bottom */
	static List<List<GuiMenu.SubComponent>> lineGroups(List<GuiMenu.SubComponent> subs) {
		List<GuiMenu.SubComponent> sorted = new ArrayList<>(subs);
		sorted.sort((a, b) -> Float.compare(b.getMinY() + b.getMaxY(), a.getMinY() + a.getMaxY()));
		List<List<GuiMenu.SubComponent>> lines = new ArrayList<>();
		float lastCenter = Float.NaN;
		for (GuiMenu.SubComponent sub : sorted) {
			float center = (sub.getMinY() + sub.getMaxY()) / 2;
			if (lines.isEmpty() || Math.abs(center - lastCenter) > 0.05f) lines.add(new ArrayList<>());
			lastCenter = center;
			lines.get(lines.size() - 1).add(sub);
		}
		lines.forEach(line -> line.sort((a, b) -> Float.compare(a.getMinX(), b.getMinX())));
		return lines;
	}

	private static boolean isButtonGrid(GuiMenu menu) {
		List<GuiMenu.SubComponent> subs = visibleSubs(menu);
		if (subs.size() < 4 || !subs.stream().allMatch(sub -> isButton(inner(sub)))) return false;
		List<List<GuiMenu.SubComponent>> lines = lineGroups(subs);
		return lines.size() >= 2 && lines.stream().allMatch(line -> line.size() == lines.get(0).size());
	}

	private JPanel buttonGrid(GuiMenu menu) {
		List<List<GuiMenu.SubComponent>> lines = lineGroups(visibleSubs(menu));
		int columns = lines.get(0).size();
		JPanel grid = new JPanel(new GridLayout(lines.size(), columns, Theme.SPACE_SM, Theme.SPACE_SM));
		grid.setOpaque(false);
		for (List<GuiMenu.SubComponent> line : lines) {
			for (GuiMenu.SubComponent sub : line) grid.add(widgets.create(sub));
		}
		grid.setPreferredSize(new Dimension(columns * 150, lines.size() * 56));
		JPanel holder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
		holder.setOpaque(false);
		holder.add(grid);
		return holder;
	}

	private static void collectNested(GuiMenu menu, List<List<GuiMenu.SubComponent>> out) {
		List<GuiMenu.SubComponent> direct = new ArrayList<>();
		List<GuiMenu> deeper = new ArrayList<>();
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			if (inner(sub) == null || hidden(sub) || isDecoration(inner(sub))) continue;
			if (inner(sub) instanceof GuiMenu inside) deeper.add(inside); else direct.add(sub);
		}
		out.addAll(segmentsOf(direct));
		for (GuiMenu inside : deeper) collectNested(inside, out);
	}

	/** Splits the components of an old layout in horizontal segments of related components, in reading order */
	private static List<List<GuiMenu.SubComponent>> segmentsOf(List<GuiMenu.SubComponent> subs) {
		subs.sort((a, b) -> Float.compare(b.getMinY() + b.getMaxY(), a.getMinY() + a.getMaxY()));
		List<List<GuiMenu.SubComponent>> lines = new ArrayList<>();
		float lineMin = 0, lineMax = 0;
		for (GuiMenu.SubComponent sub : subs) {
			float center = (sub.getMinY() + sub.getMaxY()) / 2;
			// a component also belongs to the line when most of its height lies within it (check boxes are small)
			float overlap = Math.min(sub.getMaxY(), lineMax) - Math.max(sub.getMinY(), lineMin);
			float height = sub.getMaxY() - sub.getMinY();
			// a component sitting exactly on the edge of a line belongs to the next one, and a component taller
			// than the line cannot be an item inside it
			boolean sameLine = !lines.isEmpty() && (center < lineMax - 0.005f && center > lineMin + 0.005f
					|| overlap >= 0.4f * height && height <= lineMax - lineMin);
			if (!sameLine) {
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
			// a line that only holds the right-hand column stays in that column, so it is not mixed with the left one
			int column = line.get(0).getMinX() >= 0.5f ? 1 : 0;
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
		return segments;
	}

	/** A short label alone on its line, followed by a button, is the title of a group of controls (a sentence is not) */
	private static boolean isHeading(List<GuiMenu.SubComponent> segment, List<GuiMenu.SubComponent> next) {
		if (segment.size() != 1 || !isLabel(inner(segment.get(0))) || next.isEmpty() || !isButton(inner(next.get(0)))) return false;
		String text = FormWidgets.textOf(inner(segment.get(0))).trim();
		return text.length() <= 40 && !text.toLowerCase().startsWith("note");
	}

	/** A label alone on its line, followed by controls, is the title of a group of controls */
	private static boolean hasHeadings(List<List<GuiMenu.SubComponent>> segments) {
		for (int i = 0; i + 1 < segments.size(); i++) {
			List<GuiMenu.SubComponent> segment = segments.get(i), next = segments.get(i + 1);
			if (isHeading(segment, next)) return true;
		}
		return false;
	}

	/** One titled section per heading, each holding the controls that follow it */
	private void buildGrouped(List<List<GuiMenu.SubComponent>> segments) {
		List<String> titles = new ArrayList<>();
		List<JPanel> bodies = new ArrayList<>();
		JPanel body = new FormRows();
		JPanel buttons = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		buttons.setOpaque(false);
		String title = "";
		List<String> notes = new ArrayList<>();
		for (int i = 0; i < segments.size(); i++) {
			List<GuiMenu.SubComponent> segment = segments.get(i);
			boolean heading = i + 1 < segments.size() && isHeading(segment, segments.get(i + 1));
			if (heading) {
				if (buttons.getComponentCount() > 0) body.add(buttons);
				if (body.getComponentCount() > 0) { titles.add(title); bodies.add(body); }
				body = new FormRows();
				buttons = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
				buttons.setOpaque(false);
				title = FormWidgets.textOf(inner(segment.get(0))).replaceAll(":\\s*$", "");
				continue;
			}
			String pending = null;
			for (int j = 0; j < segment.size(); j++) {
				GuiMenu.SubComponent sub = segment.get(j);
				GuiComponent c = inner(sub);
				if (isLabel(c)) {
					pending = joinLabels(pending, FormWidgets.textOf(c), notes);
					continue;
				}
				String label = pending;
				pending = null;
				if (c instanceof CheckboxComponent && j + 1 < segment.size() && isLabel(inner(segment.get(j + 1)))) {
					if (label != null) notes.add(label);
					label = FormWidgets.textOf(inner(segment.get(++j)));
				}
				if (c instanceof CheckboxComponent box && label != null) {
					JPanel toggle = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
					toggle.setOpaque(false);
					toggle.add(widgets.checkBox(box, label.replaceAll(":\\s*$", "")));
					body.add(toggle);
				} else if (label != null) {
					List<GuiMenu.SubComponent> group = companions(segment, j);
					j += group.size() - 1;
					body.add(labeledRow(label, group));
				} else {
					buttons.add(widgets.create(sub));
				}
			}
			if (pending != null) notes.add(pending);
		}
		if (buttons.getComponentCount() > 0) body.add(buttons);
		if (body.getComponentCount() > 0) { titles.add(title); bodies.add(body); }
		addNotes(notes);
		for (int i = 0; i < bodies.size(); i++) rows.add(new FormSection(titles.get(i), bodies.get(i), !titles.get(i).isEmpty()));
		rows.revalidate();
		rows.repaint();
	}

	/**
	 * Buttons that each have a one-line description right below them (a screen that asks to pick one way of doing
	 * something) become a list of choices, each button next to its description. The other segments are returned.
	 */
	private List<List<GuiMenu.SubComponent>> withChoiceList(List<List<GuiMenu.SubComponent>> segments) {
		List<List<GuiMenu.SubComponent>> rest = new ArrayList<>(segments);
		List<GuiMenu.SubComponent[]> pairs = new ArrayList<>();
		for (int i = 0; i + 1 < segments.size(); i++) {
			List<GuiMenu.SubComponent> a = segments.get(i), b = segments.get(i + 1);
			if (a.size() != 1 || b.size() != 1 || !isButton(inner(a.get(0))) || !isLabel(inner(b.get(0)))) continue;
			float gap = a.get(0).getMinY() - b.get(0).getMaxY();
			if (gap > 0.04f || b.get(0).getMinX() < a.get(0).getMinX() - 0.01f) continue;
			pairs.add(new GuiMenu.SubComponent[] { a.get(0), b.get(0) });
			rest.remove(a);
			rest.remove(b);
			i++;
		}
		if (pairs.size() < 2) return segments;
		JPanel list = new JPanel(new GridBagLayout());
		list.setOpaque(false);
		GridBagConstraints c = new GridBagConstraints();
		c.gridy = 0;
		c.insets = new Insets(Theme.SPACE_SM, 0, Theme.SPACE_SM, Theme.SPACE_LG);
		c.anchor = GridBagConstraints.WEST;
		for (GuiMenu.SubComponent[] pair : pairs) {
			c.gridx = 0;
			c.fill = GridBagConstraints.HORIZONTAL;
			c.weightx = 0;
			list.add(widgets.create(pair[0]), c);
			c.gridx = 1;
			c.fill = GridBagConstraints.NONE;
			c.weightx = 1;
			JLabel description = new JLabel(FormWidgets.textOf(inner(pair[1])));
			description.setFont(Theme.body(12f));
			description.setForeground(Theme.TEXT_MUTED);
			list.add(description, c);
			c.gridy++;
		}
		rows.add(new FormSection("Choose one", list, true));
		return rest;
	}

	/** Shows the explanatory texts of the old layout as one muted paragraph, without the hints about scrolling */
	private void addNotes(List<String> notes) {
		List<String> useful = new ArrayList<>();
		for (String note : notes) {
			String t = note.trim();
			if (t.length() > 2 && !t.equalsIgnoreCase("note:") && !t.toLowerCase().contains("scroll down")) useful.add(t);
		}
		if (!useful.isEmpty()) rows.add(noteArea(String.join(useful.size() > 3 ? "\n" : " ", useful)));
	}

	private JComponent noteArea(String text) {
		JTextArea note = new JTextArea(text);
		note.setEditable(false);
		note.setFocusable(false);
		note.setOpaque(false);
		note.setLineWrap(true);
		note.setWrapStyleWord(true);
		note.setFont(Theme.body(12f));
		note.setForeground(Theme.TEXT_MUTED);
		note.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
		return note;
	}

	/** Two labels in a row: "Selection icon:" followed by its value reads as one label, otherwise the first one is a note */
	private static String joinLabels(String previous, String next, List<String> notes) {
		if (previous == null) return next;
		if (previous.trim().equalsIgnoreCase("note:")) return next; // only introduces the text that follows
		if (previous.trim().endsWith(":")) return previous.trim() + " " + next.trim();
		notes.add(previous);
		return next;
	}

	/** The controls that directly follow a control without a label of their own belong to the same setting */
	private static List<GuiMenu.SubComponent> companions(List<GuiMenu.SubComponent> segment, int index) {
		List<GuiMenu.SubComponent> group = new ArrayList<>();
		group.add(segment.get(index));
		for (int k = index + 1; k < segment.size(); k++) {
			GuiComponent next = inner(segment.get(k));
			if (isLabel(next) || next instanceof CheckboxComponent) break;
			group.add(segment.get(k));
		}
		return group;
	}

	/** A row with the (explained) name of a setting on the left and its control(s) on the right */
	private JPanel labeledRow(String label, List<GuiMenu.SubComponent> subs) {
		JPanel row = new JPanel(new BorderLayout(Theme.SPACE_LG, 0));
		row.setOpaque(false);
		row.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
		String key = label.replaceAll(":\\s*$", "").toLowerCase();
		String text = label.replaceAll(":\\s*$", "").replace("&", "&amp;").replace("<", "&lt;");
		String help = FormHints.HELP.get(key);
		JLabel name = new JLabel("<html><body style='width:230px'><span style='color:#E4E6EA'>" + text + "</span>"
				+ (help == null ? "" : "<br><span style='font-size:10px;color:#8A90A6'>" + help + "</span>") + "</body></html>");
		name.setFont(Theme.body(13f));
		JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		controls.setOpaque(false);
		for (GuiMenu.SubComponent sub : subs) controls.add(widgets.create(sub));
		JPanel holder = new JPanel(new GridBagLayout()); // centers the controls vertically
		holder.setOpaque(false);
		GridBagConstraints west = new GridBagConstraints();
		west.anchor = GridBagConstraints.WEST;
		west.weightx = 1;
		holder.add(controls, west);
		row.add(name, BorderLayout.WEST);
		row.add(holder, BorderLayout.CENTER);
		return row;
	}

	/** Groups the controls in sections: properties (label + control), tiles for sub screens, and plain actions */
	private void buildSections(List<List<GuiMenu.SubComponent>> allSegments) {
		List<List<GuiMenu.SubComponent>> segments = withChoiceList(allSegments);
		if (hasHeadings(segments)) {
			buildGrouped(segments);
			return;
		}
		JPanel properties = new FormRows(), numbers = new FormRows(), actions = new FormRows();
		JPanel toggles = new JPanel(new WrapLayout(FlowLayout.LEFT, 32, 4));
		toggles.setOpaque(false);
		int numberCount = 0, toggleCount = 0;
		ResponsiveGrid tiles = new ResponsiveGrid();
		List<String> notes = new ArrayList<>();
		int propertyCount = 0, actionCount = 0;
		boolean hasAdd = false;
		JPanel actionRow = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		actionRow.setOpaque(false);

		// an item editor offers the essential fields first; the rest becomes "advanced"
		java.util.Set<String> found = new java.util.HashSet<>();
		for (List<GuiMenu.SubComponent> segment : segments) {
			for (GuiMenu.SubComponent sub : segment) {
				if (isLabel(inner(sub))) {
					String key = FormWidgets.textOf(inner(sub)).replaceAll(":\\s*$", "").toLowerCase();
					if (FormHints.ESSENTIAL.contains(key)) found.add(key);
				}
			}
		}
		boolean guided = found.size() >= 3;
		JPanel basics = new FormRows();
		int basicsCount = 0;
		TextEditField displayField = null, nameField = null;
		GuiComponent typeButton = null;

		String pendingLabel = null;
		for (List<GuiMenu.SubComponent> segment : segments) {
			// a lone label at the end of a segment belongs to the control that starts the next one (label above field)
			if (pendingLabel != null && !(segment.size() > 0 && !isLabel(inner(segment.get(0))))) {
				notes.add(pendingLabel);
				pendingLabel = null;
			}
			for (int i = 0; i < segment.size(); i++) {
				GuiMenu.SubComponent sub = segment.get(i);
				GuiComponent c = inner(sub);
				if (isLabel(c)) {
					pendingLabel = joinLabels(pendingLabel, FormWidgets.textOf(c), notes);
					continue;
				}
				String label = pendingLabel;
				pendingLabel = null;
				// in the old layout, the text of a check box is to its right
				if (c instanceof CheckboxComponent && i + 1 < segment.size() && isLabel(inner(segment.get(i + 1)))) {
					if (label != null) notes.add(label);
					label = FormWidgets.textOf(inner(segment.get(++i)));
				}
				if (label != null && isButton(c) && FormWidgets.textOf(c).endsWith("...") && !FormWidgets.textOf(c).equals("Load texture...")) {
					String title = label != null ? label.replaceAll(":\\s*$", "") : FormWidgets.textOf(c).replaceAll("\\.\\.\\.$", "");
					tiles.add(new Card(title, "Edit...", () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
				} else if (label != null && c instanceof CheckboxComponent box) {
					// a toggle: its full text sits next to the check box
					JPanel toggle = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
					toggle.setOpaque(false);
					toggle.add(widgets.checkBox(box, label.replaceAll(":\\s*$", "")));
					// the value that goes with the option (like a maximum) stays next to it
					while (i + 1 < segment.size() && !isLabel(inner(segment.get(i + 1))) && !(inner(segment.get(i + 1)) instanceof CheckboxComponent)) {
						toggle.add(widgets.create(segment.get(++i)));
					}
					toggles.add(toggle);
					toggleCount++;
				} else if (label != null) {
					String key = label.replaceAll(":\\s*$", "").toLowerCase();
					if (guided && FormHints.ESSENTIAL.contains(key)) {
						if (key.equals("display name") && c instanceof TextEditField f) displayField = f;
						if (key.equals("name") && c instanceof TextEditField f) nameField = f;
						if (key.equals("internal item type")) typeButton = c;
					}
					List<GuiMenu.SubComponent> group = companions(segment, i);
					i += group.size() - 1;
					JPanel row = labeledRow(label, group);
					boolean typeSpecific = guided && !FormHints.ESSENTIAL.contains(key) && !FormHints.COMMON.contains(key)
							&& !(c instanceof IntEditField || c instanceof FloatEditField);
					if (guided && (FormHints.ESSENTIAL.contains(key) || typeSpecific)) { basics.add(row); basicsCount++; }
					else if (c instanceof IntEditField || c instanceof FloatEditField) { numbers.add(row); numberCount++; }
					else { properties.add(row); propertyCount++; }
				} else if (c instanceof nl.knokko.customitems.editor.menu.edit.recipe.result.ResultComponent) {
					properties.add(labeledRow("Result", List.of(sub)));
					propertyCount++;
				} else {
					actionRow.add(widgets.create(sub));
					actionCount++;
					if (c instanceof CheckboxComponent) {
						System.err.println("LegacyForm: a check box without text in " + menu.getClass().getName()); // a layout the form does not understand
					}
					String text = FormWidgets.textOf(c).toLowerCase();
					if (text.startsWith("add") || text.equals("+")) hasAdd = true;
				}
			}
		}
		if (pendingLabel != null) notes.add(pendingLabel);
		if (actionCount > 0) actions.add(actionRow);

		if (hasAdd && propertyCount + numberCount + toggleCount + tiles.getComponentCount() == 0) {
			notes.add("Nothing here yet. Use the Add button below to create the first entry.");
		}
		addNotes(notes);
		List<String> names = new ArrayList<>();
		List<JPanel> bodies = new ArrayList<>();
		if (propertyCount > 0) { names.add("General (" + propertyCount + ")"); bodies.add(properties); }
		if (numberCount > 0) { names.add("Values (" + numberCount + ")"); bodies.add(numbers); }
		if (toggleCount > 0) {
			JPanel holder = new FormRows();
			holder.add(toggles);
			names.add("Options (" + toggleCount + ")");
			bodies.add(holder);
		}
		if (tiles.getComponentCount() > 0) {
			JPanel holder = new FormRows();
			holder.add(tiles);
			names.add("Configuration (" + tiles.getComponentCount() + ")");
			bodies.add(holder);
		}
		if (actionCount > 0) { names.add("Actions"); bodies.add(actions); }

		JPanel target = rows;
		JPanel advanced = null;
		if (guided && basicsCount > 0) {
			basics.add(new ItemPreview(nameField, displayField, typeButton, syncs), 0);
			rows.add(new FormSection("Basics", basics, true));
			if (!bodies.isEmpty()) {
				advanced = new FormRows();
				advanced.setVisible(Boolean.getBoolean("kci.showAdvanced")); // the property is for screenshots
				target = advanced;
				JPanel panel = advanced;
				KButton toggle = new KButton("Show advanced settings", KButton.Kind.SECONDARY, null);
				toggle.addActionListener(e -> {
					panel.setVisible(!panel.isVisible());
					toggle.setText(panel.isVisible() ? "Hide advanced settings" : "Show advanced settings");
					rows.revalidate();
					rows.repaint();
				});
				JPanel toggleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
				toggleRow.setOpaque(false);
				toggleRow.add(toggle);
				rows.add(toggleRow);
				rows.add(advanced);
			}
		}
		if (bodies.size() == 1) {
			target.add(new FormSection("", bodies.get(0), false));
		} else if (bodies.size() > 1 && propertyCount + numberCount + toggleCount + tiles.getComponentCount() + actionCount < 12) {
			// a small screen fits on one page: titled sections, no tabs
			for (int i = 0; i < bodies.size(); i++) target.add(new FormSection(names.get(i).replaceAll(" \\(\\d+\\)$", ""), bodies.get(i), true));
		} else if (bodies.size() > 1) {
			// one category at a time instead of one huge page
			selectedTab = Math.min(selectedTab, bodies.size() - 1);
			List<FormSection> cards = new ArrayList<>();
			FormTabs bar = new FormTabs(names, selectedTab, index -> {
				selectedTab = index;
				for (int i = 0; i < cards.size(); i++) cards.get(i).setVisible(i == index);
				rows.revalidate();
				rows.repaint();
			});
			target.add(bar);
			for (int i = 0; i < bodies.size(); i++) {
				FormSection card = new FormSection("", bodies.get(i), false);
				card.setVisible(i == selectedTab);
				cards.add(card);
				target.add(card);
			}
		}
		rows.revalidate();
		rows.repaint();
	}

	/** A screen that only offers choices: a responsive grid of cards, in alphabetical order */
	private void buildChoiceGrid(List<GuiMenu.SubComponent> subs) {
		subs.sort((a, b) -> FormWidgets.textOf(inner(a)).compareToIgnoreCase(FormWidgets.textOf(inner(b))));
		ResponsiveGrid grid = new ResponsiveGrid();
		for (GuiMenu.SubComponent sub : subs) {
			GuiComponent c = inner(sub);
			grid.add(Card.choice(FormWidgets.textOf(c), () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
		}
		rows.add(grid);
		rows.revalidate();
		rows.repaint();
	}
}
