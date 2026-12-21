package nl.knokko.customitems.editor.ui;

import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.WrapperComponent;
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

	/** The few fields that are enough to create an item; everything else is tucked away as advanced */
	private static final java.util.Set<String> ESSENTIAL = java.util.Set.of("name", "display name", "internal item type", "texture");

	/**
	 * Settings that every item (or every tool) has. A setting that is not listed here belongs to the specific kind of
	 * item that is edited (the block of a block item, the projectile of a gun...), so it is shown among the basics.
	 */
	private static final java.util.Set<String> COMMON = java.util.Set.of(
			"alias", "lore", "attribute modifiers", "default enchantments", "item flags", "model", "on-hit player effects",
			"on-hit target effects", "commands", "replace on right click", "held/equipped potion effects",
			"nbt [1.12 to 1.20]", "attack range multiplier", "update automatically", "keep on death", "multi block break",
			"special melee damage source [1.12 to 1.18]", "attack effects", "wiki visibility", "custom melee damage source",
			"custom shoot damage source", "furnace burn time", "requires 2 hands", "is indestructible while dropped",
			"allow enchanting", "allow anvil actions", "max uses", "repair item", "durability loss on attack",
			"durability loss on block break", "ammo system", "requires permission");

	private static final java.util.Map<String, String> HELP = java.util.Map.ofEntries(
			java.util.Map.entry("name", "Internal name, unique in this item set. Used in commands, so avoid spaces."),
			java.util.Map.entry("display name", "The name players see in game. Supports color codes like &a."),
			java.util.Map.entry("internal item type", "The vanilla item this one is based on. It decides the basic behavior."),
			java.util.Map.entry("texture", "The image shown for this item. Load textures in the Textures category."),
			java.util.Map.entry("block", "The custom block that this item places when used."),
			java.util.Map.entry("projectile", "The projectile that is launched when the item is used."),
			java.util.Map.entry("alias", "Optional second name that can be used in commands."),
			java.util.Map.entry("max uses", "How many times the item can be used before it breaks. -1 makes it unbreakable."),
			java.util.Map.entry("repair item", "The item that repairs this one in an anvil."),
			java.util.Map.entry("update automatically", "Replaces old copies in inventories when you change this item."),
			java.util.Map.entry("keep on death", "The owner keeps the item when they die."),
			java.util.Map.entry("requires 2 hands", "Cannot be used while the other hand holds something."),
			java.util.Map.entry("wiki visibility", "Whether the item appears in the generated wiki."),
			java.util.Map.entry("furnace burn time", "Ticks this item burns as fuel in a furnace. 0 means it is no fuel."),
			java.util.Map.entry("attack range multiplier", "Scales how far the item can hit. 1 is the normal range.")
	);

	private final GuiMenu menu;
	private final JPanel rows = new Rows();
	private int selectedTab;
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
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			GuiComponent c = inner(sub);
			list.add(c);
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
					|| c instanceof SimpleImageComponent || isDecoration(c))) {
				System.err.println("LegacyForm cannot show a component of type " + c.getClass().getName());
				return false;
			}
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

	/** Plain colored areas of the old layout (backgrounds, separators): the native form has no use for them */
	private static boolean isDecoration(GuiComponent c) {
		return c instanceof SimpleColorComponent || c instanceof ConditionalColorComponent || c instanceof MouseColorComponent;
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
		subs.removeIf(sub -> inner(sub) == null || isHeaderButton(inner(sub)) || isDecoration(inner(sub)));
		List<GuiMenu.SubComponent> direct = new ArrayList<>();
		List<GuiMenu> nested = new ArrayList<>();
		for (GuiMenu.SubComponent sub : subs) {
			if (inner(sub) instanceof GuiMenu inside) nested.add(inside); else direct.add(sub);
		}
		if (nested.isEmpty() && direct.size() >= 4 && direct.stream().allMatch(sub -> isButton(inner(sub)))) {
			buildChoiceGrid(direct);
			return;
		}
		// menus nested inside this one (settings groups, for instance) are laid out after the direct components
		List<List<GuiMenu.SubComponent>> segments = segmentsOf(direct);
		for (GuiMenu inside : nested) collectNested(inside, segments);
		buildSections(segments);
	}

	private static void collectNested(GuiMenu menu, List<List<GuiMenu.SubComponent>> out) {
		List<GuiMenu.SubComponent> direct = new ArrayList<>();
		List<GuiMenu> deeper = new ArrayList<>();
		for (GuiMenu.SubComponent sub : menu.getComponents()) {
			if (inner(sub) == null || isDecoration(inner(sub))) continue;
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
		return segments;
	}

	/** A label alone on its line, followed by controls, is the title of a group of controls */
	private static boolean hasHeadings(List<List<GuiMenu.SubComponent>> segments) {
		for (int i = 0; i + 1 < segments.size(); i++) {
			List<GuiMenu.SubComponent> segment = segments.get(i), next = segments.get(i + 1);
			if (segment.size() == 1 && isLabel(inner(segment.get(0))) && !next.isEmpty() && isButton(inner(next.get(0)))) return true;
		}
		return false;
	}

	/** One titled section per heading, each holding the controls that follow it */
	private void buildGrouped(List<List<GuiMenu.SubComponent>> segments) {
		List<String> titles = new ArrayList<>();
		List<JPanel> bodies = new ArrayList<>();
		JPanel body = new Rows();
		JPanel buttons = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		buttons.setOpaque(false);
		String title = "";
		List<String> notes = new ArrayList<>();
		for (int i = 0; i < segments.size(); i++) {
			List<GuiMenu.SubComponent> segment = segments.get(i);
			boolean heading = segment.size() == 1 && isLabel(inner(segment.get(0))) && i + 1 < segments.size()
					&& !segments.get(i + 1).isEmpty() && isButton(inner(segments.get(i + 1).get(0)));
			if (heading) {
				if (buttons.getComponentCount() > 0) body.add(buttons);
				if (body.getComponentCount() > 0) { titles.add(title); bodies.add(body); }
				body = new Rows();
				buttons = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
				buttons.setOpaque(false);
				title = textOf(inner(segment.get(0))).replaceAll(":\\s*$", "");
				continue;
			}
			String pending = null;
			for (int j = 0; j < segment.size(); j++) {
				GuiMenu.SubComponent sub = segment.get(j);
				GuiComponent c = inner(sub);
				if (isLabel(c)) {
					if (pending != null) notes.add(pending);
					pending = textOf(c);
					continue;
				}
				String label = pending;
				pending = null;
				if (c instanceof CheckboxComponent box && label == null && j + 1 < segment.size() && isLabel(inner(segment.get(j + 1)))) {
					label = textOf(inner(segment.get(++j)));
				}
				if (c instanceof CheckboxComponent box && label != null) {
					JPanel toggle = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
					toggle.setOpaque(false);
					toggle.add(checkBox(box, label.replaceAll(":\\s*$", "")));
					body.add(toggle);
				} else if (label != null) {
					List<GuiMenu.SubComponent> group = companions(segment, j);
					j += group.size() - 1;
					body.add(labeledRow(label, group));
				} else {
					buttons.add(widget(sub));
				}
			}
			if (pending != null) notes.add(pending);
		}
		if (buttons.getComponentCount() > 0) body.add(buttons);
		if (body.getComponentCount() > 0) { titles.add(title); bodies.add(body); }
		if (!notes.isEmpty()) rows.add(noteArea(String.join(notes.size() > 3 ? "\n" : " ", notes)));
		for (int i = 0; i < bodies.size(); i++) rows.add(new Section(titles.get(i), bodies.get(i), !titles.get(i).isEmpty()));
		rows.revalidate();
		rows.repaint();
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
		String help = HELP.get(key);
		JLabel name = new JLabel("<html><body style='width:230px'><span style='color:#E4E6EA'>" + text + "</span>"
				+ (help == null ? "" : "<br><span style='font-size:10px;color:#8A90A6'>" + help + "</span>") + "</body></html>");
		name.setFont(Theme.body(13f));
		JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		controls.setOpaque(false);
		for (GuiMenu.SubComponent sub : subs) controls.add(widget(sub));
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
	private void buildSections(List<List<GuiMenu.SubComponent>> segments) {
		if (hasHeadings(segments)) {
			buildGrouped(segments);
			return;
		}
		JPanel properties = new Rows(), numbers = new Rows(), actions = new Rows();
		JPanel toggles = new JPanel(new WrapLayout(FlowLayout.LEFT, 32, 4));
		toggles.setOpaque(false);
		int numberCount = 0, toggleCount = 0;
		ResponsiveGrid tiles = new ResponsiveGrid();
		List<String> notes = new ArrayList<>();
		int propertyCount = 0, actionCount = 0;
		JPanel actionRow = new JPanel(new WrapLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		actionRow.setOpaque(false);

		// an item editor offers the essential fields first; the rest becomes "advanced"
		java.util.Set<String> found = new java.util.HashSet<>();
		for (List<GuiMenu.SubComponent> segment : segments) {
			for (GuiMenu.SubComponent sub : segment) {
				if (isLabel(inner(sub))) {
					String key = textOf(inner(sub)).replaceAll(":\\s*$", "").toLowerCase();
					if (ESSENTIAL.contains(key)) found.add(key);
				}
			}
		}
		boolean guided = found.size() >= 3;
		JPanel basics = new Rows();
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
				if (label != null && isButton(c) && textOf(c).endsWith("...") && !textOf(c).equals("Load texture...")) {
					String title = label != null ? label.replaceAll(":\\s*$", "") : textOf(c).replaceAll("\\.\\.\\.$", "");
					tiles.add(new Card(title, "Edit...", () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
				} else if (label != null && c instanceof CheckboxComponent box) {
					// a toggle: its full text sits next to the check box
					toggles.add(checkBox(box, label.replaceAll(":\\s*$", "")));
					toggleCount++;
				} else if (label != null) {
					String key = label.replaceAll(":\\s*$", "").toLowerCase();
					if (guided && ESSENTIAL.contains(key)) {
						if (key.equals("display name") && c instanceof TextEditField f) displayField = f;
						if (key.equals("name") && c instanceof TextEditField f) nameField = f;
						if (key.equals("internal item type")) typeButton = c;
					}
					List<GuiMenu.SubComponent> group = companions(segment, i);
					i += group.size() - 1;
					JPanel row = labeledRow(label, group);
					boolean typeSpecific = guided && !ESSENTIAL.contains(key) && !COMMON.contains(key)
							&& !(c instanceof IntEditField || c instanceof FloatEditField);
					if (guided && (ESSENTIAL.contains(key) || typeSpecific)) { basics.add(row); basicsCount++; }
					else if (c instanceof IntEditField || c instanceof FloatEditField) { numbers.add(row); numberCount++; }
					else { properties.add(row); propertyCount++; }
				} else {
					actionRow.add(widget(sub));
					actionCount++;
				}
			}
		}
		if (pendingLabel != null) notes.add(pendingLabel);
		if (actionCount > 0) actions.add(actionRow);

		if (!notes.isEmpty()) {
			JTextArea note = new JTextArea(String.join(notes.size() > 3 ? "\n" : " ", notes));
			note.setEditable(false);
			note.setFocusable(false);
			note.setOpaque(false);
			note.setLineWrap(true);
			note.setWrapStyleWord(true);
			note.setFont(Theme.body(12f));
			note.setForeground(Theme.TEXT_MUTED);
			note.setBorder(BorderFactory.createEmptyBorder(0, 2, 4, 0));
			rows.add(note);
		}
		List<String> names = new ArrayList<>();
		List<JPanel> bodies = new ArrayList<>();
		if (propertyCount > 0) { names.add("General (" + propertyCount + ")"); bodies.add(properties); }
		if (numberCount > 0) { names.add("Values (" + numberCount + ")"); bodies.add(numbers); }
		if (toggleCount > 0) {
			JPanel holder = new Rows();
			holder.add(toggles);
			names.add("Options (" + toggleCount + ")");
			bodies.add(holder);
		}
		if (tiles.getComponentCount() > 0) {
			JPanel holder = new Rows();
			holder.add(tiles);
			names.add("Configuration (" + tiles.getComponentCount() + ")");
			bodies.add(holder);
		}
		if (actionCount > 0) { names.add("Actions"); bodies.add(actions); }

		JPanel target = rows;
		JPanel advanced = null;
		if (guided && basicsCount > 0) {
			basics.add(new Preview(nameField, displayField, typeButton, syncs), 0);
			rows.add(new Section("Basics", basics, true));
			if (!bodies.isEmpty()) {
				advanced = new Rows();
				advanced.setVisible(false);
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
			target.add(new Section("", bodies.get(0), false));
		} else if (bodies.size() > 1 && propertyCount + numberCount + toggleCount + tiles.getComponentCount() + actionCount < 12) {
			// a small screen fits on one page: titled sections, no tabs
			for (int i = 0; i < bodies.size(); i++) target.add(new Section(names.get(i).replaceAll(" \\(\\d+\\)$", ""), bodies.get(i), true));
		} else if (bodies.size() > 1) {
			// one category at a time instead of one huge page
			selectedTab = Math.min(selectedTab, bodies.size() - 1);
			List<Section> cards = new ArrayList<>();
			TabBar bar = new TabBar(names, selectedTab, index -> {
				selectedTab = index;
				for (int i = 0; i < cards.size(); i++) cards.get(i).setVisible(i == index);
				rows.revalidate();
				rows.repaint();
			});
			target.add(bar);
			for (int i = 0; i < bodies.size(); i++) {
				Section card = new Section("", bodies.get(i), false);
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
		subs.sort((a, b) -> textOf(inner(a)).compareToIgnoreCase(textOf(inner(b))));
		ResponsiveGrid grid = new ResponsiveGrid();
		for (GuiMenu.SubComponent sub : subs) {
			GuiComponent c = inner(sub);
			grid.add(Card.choice(textOf(c), () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT)));
		}
		rows.add(grid);
		rows.revalidate();
		rows.repaint();
	}

	private JComponent widget(GuiMenu.SubComponent sub) {
		JComponent widget = createWidget(sub);
		// some controls only apply in certain cases (like the material of the type "Other"): follow their wrapper
		if (sub.getComponent() instanceof WrapperComponent<?> wrapper) {
			widget.setVisible(wrapper.isActive());
			syncs.add(() -> {
				if (widget.isVisible() != wrapper.isActive()) {
					widget.setVisible(wrapper.isActive());
					widget.getParent().revalidate();
				}
			});
		}
		return widget;
	}

	private JComponent createWidget(GuiMenu.SubComponent sub) {
		GuiComponent c = inner(sub);
		if (c instanceof TextEditField field) return textField(field, sub);
		if (c instanceof CheckboxComponent box) return checkBox(box, "");
		if (c instanceof SimpleImageComponent image) return image(image);
		if (c instanceof DynamicTextButton || c instanceof TextButton) return button(c);
		if (c instanceof DynamicTextComponent || c instanceof TextComponent) return label(c);
		return new JPanel(); // unknown kind of component: nothing to show
	}

	private static String textOf(GuiComponent c) {
		return c instanceof DynamicTextComponent d ? d.getText() : ((TextComponent) c).getText();
	}

	/** A small preview of an image of the old layout; clicking it forwards the click (image buttons) */
	private JComponent image(SimpleImageComponent component) {
		JLabel label = new JLabel();
		label.setPreferredSize(new Dimension(40, 40));
		label.setHorizontalAlignment(SwingConstants.CENTER);
		label.setCursor(Cursor.getPredefinedCursor(component instanceof ImageButton ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
		label.addMouseListener(new java.awt.event.MouseAdapter() {
			@Override public void mouseClicked(java.awt.event.MouseEvent e) {
				if (component instanceof ImageButton) component.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT);
			}
		});
		syncs.add(() -> {
			var images = component.getShownImages();
			java.awt.image.BufferedImage img = images.isEmpty() ? null : images.iterator().next();
			if (img == null) { label.setIcon(null); return; }
			double scale = Math.min(36.0 / img.getWidth(), 36.0 / img.getHeight());
			int w = Math.max(1, (int) Math.round(img.getWidth() * scale)), h = Math.max(1, (int) Math.round(img.getHeight() * scale));
			Image scaled = img.getScaledInstance(w, h, Image.SCALE_FAST);
			label.setIcon(new ImageIcon(scaled));
		});
		return label;
	}

	private JComponent label(GuiComponent c) {
		JLabel label = new JLabel(textOf(c));
		label.setFont(Theme.body(13f));
		label.setForeground(Theme.TEXT);
		label.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
		syncs.add(() -> {
			if (!label.getText().equals(textOf(c))) label.setText(textOf(c));
			if (c instanceof ConditionalTextComponent conditional) label.setVisible(conditional.isShown());
		});
		return label;
	}

	private JComponent button(GuiComponent c) {
		String text = textOf(c);
		KButton button = new KButton(friendly(text), iconFor(text), kindOf(text), () -> c.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT));
		syncs.add(() -> {
			String current = friendly(textOf(c));
			if (!button.getText().equals(current)) { button.setText(current); button.revalidate(); }
			boolean enabled = !(c instanceof ConditionalTextButton conditional) || conditional.isEnabled();
			if (button.isEnabled() != enabled) button.setEnabled(enabled);
		});
		return button;
	}

	/** Symbol-only buttons of the old layout get a readable name */
	private static String friendly(String text) {
		return switch (text.trim()) {
			case "+" -> "Add";
			case "-", "x", "X" -> "Remove";
			default -> text;
		};
	}

	private static Icon iconFor(String text) {
		return switch (text.trim()) {
			case "+" -> Icon.PLUS;
			case "-", "x", "X" -> Icon.TRASH;
			default -> null;
		};
	}

	private static KButton.Kind kindOf(String text) {
		String t = text.toLowerCase();
		if (t.equals("?") || t.startsWith("back") || t.startsWith("cancel") || t.startsWith("quit")) return KButton.Kind.GHOST;
		if (t.startsWith("delete") || t.startsWith("remove") || t.equals("-") || t.equals("x")) return KButton.Kind.DANGER;
		return KButton.Kind.SECONDARY;
	}

	private JComponent textField(TextEditField field, GuiMenu.SubComponent sub) {
		JTextField input = new JTextField(field.getText());
		boolean number = field instanceof IntEditField || field instanceof FloatEditField;
		int width = number ? 150 : Math.max(300, Math.min(600, 40 + 8 * field.getText().length())); // room to read the text
		Dimension size = new Dimension(width, 36);
		input.setPreferredSize(size);
		input.setMinimumSize(size);
		input.setCaretPosition(0);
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
				if (!row.isVisible()) continue;
				row.setSize(width, 1);
				int h = row.getPreferredSize().height;
				if (apply) row.setBounds(0, y, width, h);
				y += h + Theme.SPACE;
			}
			return y;
		}
	}

	/** A rounded panel with a title that can be collapsed, like the property panels of design tools */
	private static class Section extends JPanel {
		private static final int PAD = 22;
		private final int header;
		private final JPanel body;
		private boolean collapsed;

		Section(String title, JPanel body, boolean showHeader) {
			super(null);
			header = showHeader ? 52 : PAD - 6;
			this.body = body;
			setOpaque(false);
			add(body);
			setCursor(Cursor.getDefaultCursor());
			addMouseListener(new java.awt.event.MouseAdapter() {
				@Override public void mouseClicked(java.awt.event.MouseEvent e) {
					if (header > 30 && e.getY() < header) {
						collapsed = !collapsed;
						body.setVisible(!collapsed);
						revalidate();
						repaint();
					}
				}
			});
			addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
				@Override public void mouseMoved(java.awt.event.MouseEvent e) {
					setCursor(Cursor.getPredefinedCursor(e.getY() < header ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
				}
			});
			this.title = title;
			setLayout(new LayoutManager() {
				@Override public void addLayoutComponent(String name, Component comp) {}
				@Override public void removeLayoutComponent(Component comp) {}
				@Override public Dimension minimumLayoutSize(Container p) { return new Dimension(200, header); }
				@Override public Dimension preferredLayoutSize(Container p) { return new Dimension(200, height(p.getWidth())); }
				@Override public void layoutContainer(Container p) {
					int w = p.getWidth() - 2 * PAD;
					body.setBounds(PAD, header, w, bodyHeight(w));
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
			return header + (collapsed ? 0 : bodyHeight(width - 2 * PAD) + PAD);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = Theme.smooth(g);
			int w = getWidth(), h = getHeight();
			g2.setColor(Theme.SURFACE);
			g2.fillRoundRect(0, 0, w, h, Theme.RADIUS * 2, Theme.RADIUS * 2);
			g2.setColor(Theme.BORDER);
			g2.drawRoundRect(0, 0, w - 1, h - 1, Theme.RADIUS * 2, Theme.RADIUS * 2);
			if (header <= 30) { g2.dispose(); return; }
			g2.setColor(Theme.TEXT);
			g2.setFont(Theme.title(14f));
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(title, PAD, (header - fm.getHeight()) / 2 + fm.getAscent());
			// chevron
			g2.setColor(Theme.TEXT_MUTED);
			g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			int cx = w - PAD - 6, cy = header / 2;
			if (collapsed) { g2.drawLine(cx - 3, cy - 5, cx + 3, cy); g2.drawLine(cx + 3, cy, cx - 3, cy + 5); }
			else { g2.drawLine(cx - 5, cy - 3, cx, cy + 3); g2.drawLine(cx, cy + 3, cx + 5, cy - 3); }
			g2.dispose();
		}
	}

	/** Row of tabs; the selected one is highlighted with the accent color */
	private static class TabBar extends JPanel {
		private final List<Tab> tabs = new ArrayList<>();

		TabBar(List<String> names, int selected, java.util.function.IntConsumer onSelect) {
			super(new FlowLayout(FlowLayout.LEFT, 6, 0));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(0, -6, 4, 0));
			for (int i = 0; i < names.size(); i++) {
				final int index = i;
				Tab tab = new Tab(names.get(i), i == selected, () -> {
					tabs.forEach(t -> t.chosen = t == tabs.get(index));
					repaint();
					onSelect.accept(index);
				});
				tabs.add(tab);
				add(tab);
			}
		}
	}

	private static class Tab extends JComponent {
		private final String name;
		private boolean chosen, over;

		Tab(String name, boolean chosen, Runnable onClick) {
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

	/** Live preview of the item being edited: sprite of its type, display name and internal name */
	private static class Preview extends JComponent {
		private String title = "", subtitle = "";
		private java.awt.image.BufferedImage sprite = PixelArt.get("gem");

		Preview(TextEditField name, TextEditField display, GuiComponent type, List<Runnable> syncs) {
			setPreferredSize(new Dimension(100, 76));
			Runnable update = () -> {
				String shown = display != null ? display.getText().replaceAll("&[0-9a-fk-or]", "") : "";
				String internal = name != null ? name.getText() : "";
				String kind = type != null ? textOf(type) : "";
				title = shown.isBlank() ? (internal.isBlank() ? "New item" : internal) : shown;
				subtitle = (internal.isBlank() ? "" : internal + "  -  ") + kind;
				java.awt.image.BufferedImage found = PixelArt.forLabel(kind);
				sprite = found != null ? found : PixelArt.get("gem");
				repaint();
			};
			update.run();
			syncs.add(update);
		}

		@Override
		protected void paintComponent(Graphics g) {
			Graphics2D g2 = Theme.smooth(g);
			int w = getWidth(), h = getHeight();
			g2.setColor(Theme.BG);
			g2.fillRoundRect(0, 0, w, h - 8, Theme.RADIUS * 2, Theme.RADIUS * 2);
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
			g2.drawImage(sprite, 16, (h - 8 - 48) / 2, 48, 48, null);
			g2.setColor(Theme.TEXT);
			g2.setFont(Theme.title(16f));
			g2.drawString(title, 80, 30);
			g2.setColor(Theme.TEXT_MUTED);
			g2.setFont(Theme.body(12f));
			g2.drawString(subtitle, 80, 50);
			g2.dispose();
		}
	}
}
