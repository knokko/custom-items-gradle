package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.recipe.ingredient.QuickActions;
import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.WrapperComponent;
import nl.knokko.gui.component.image.CheckboxComponent;
import nl.knokko.gui.component.image.ImageButton;
import nl.knokko.gui.component.image.SimpleImageComponent;
import nl.knokko.gui.component.menu.GuiMenu;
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
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Creates the Swing widget that mirrors one component of an old-gui screen (label, button, text field, check box,
 * image). Every widget forwards the user's actions to the original component, and registers a "sync" that copies the
 * state of the original component (text, enabled, checked...) back to the widget while the screen is shown.
 */
final class FormWidgets {

	private final List<Runnable> syncs;

	FormWidgets(List<Runnable> syncs) {
		this.syncs = syncs;
	}

JComponent create(GuiMenu.SubComponent sub) {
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
	GuiComponent c = LegacyForm.inner(sub);
	if (c instanceof TextEditField field) return textField(field, sub);
	if (c instanceof CheckboxComponent box) return checkBox(box, "");
	if (c instanceof SimpleImageComponent image) return image(image);
	if (c instanceof DynamicTextButton || c instanceof TextButton) return button(c);
	if (c instanceof DynamicTextComponent || c instanceof TextComponent) return label(c);
	return new JPanel(); // unknown kind of component: nothing to show
}

static String textOf(GuiComponent c) {
	if (c instanceof DynamicTextComponent d) return d.getText();
	return c instanceof TextComponent t ? t.getText() : ""; // images and other components have no text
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
	if (c instanceof QuickActions quick) {
		button.setToolTipText("Right-click for more ways to fill this cell");
		button.addMouseListener(new MouseAdapter() {
			@Override public void mouseReleased(MouseEvent e) {
				if (!SwingUtilities.isRightMouseButton(e) || !button.contains(e.getPoint())) return;
				JPopupMenu menu = new JPopupMenu();
				quick.quickActions().forEach((name, action) -> {
					JMenuItem item = new JMenuItem(name);
					item.addActionListener(a -> action.run());
					menu.add(item);
				});
				menu.show(button, e.getX(), e.getY());
			}
		});
	}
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

JComponent checkBox(CheckboxComponent box, String text) {
	JCheckBox check = new JCheckBox(text, box.isChecked());
	check.setFont(Theme.body(13f));
	check.setOpaque(false);
	check.addActionListener(e -> {
		if (box.isChecked() != check.isSelected()) box.click(0.5f, 0.5f, MouseCode.BUTTON_LEFT);
	});
	syncs.add(() -> { if (check.isSelected() != box.isChecked()) check.setSelected(box.isChecked()); });
	return check;
}
}
