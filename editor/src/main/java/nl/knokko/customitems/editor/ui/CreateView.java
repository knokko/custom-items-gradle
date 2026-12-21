package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.main.CreateMenu;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;

/** Native "New item set" screen: a name field and a Create button. */
public class CreateView extends FormPage {

	public CreateView(CreateMenu menu, Consumer<String> showError) {
		super("New item set", "Give your new item set a name. It is stored in your Custom Item Sets folder.", null);

		JTextField name = new JTextField(24);
		name.putClientProperty("JTextField.placeholderText", "my_item_set");
		name.setPreferredSize(new Dimension(320, 36));
		JLabel error = new JLabel(" ");
		error.setFont(Theme.body(12f));
		error.setForeground(Theme.DANGER);

		Runnable create = () -> {
			String problem = menu.create(name.getText());
			error.setText(problem == null ? " " : problem);
			if (problem != null) showError.accept(problem);
		};
		name.addActionListener(e -> create.run());

		JLabel label = new JLabel("NAME");
		label.setFont(Theme.bodyBold(11f));
		label.setForeground(Theme.TEXT_MUTED);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
		buttons.setOpaque(false);
		buttons.setBorder(BorderFactory.createEmptyBorder(0, -Theme.SPACE_SM, 0, 0));
		buttons.add(new KButton("Create", Icon.PLUS, KButton.Kind.PRIMARY, create));
		buttons.add(new KButton("Cancel", KButton.Kind.GHOST, menu::cancel));

		JPanel form = new JPanel();
		form.setOpaque(false);
		form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
		label.setAlignmentX(Component.LEFT_ALIGNMENT);
		label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
		form.add(label);
		name.setAlignmentX(Component.LEFT_ALIGNMENT);
		name.setMaximumSize(new Dimension(420, 36));
		error.setAlignmentX(Component.LEFT_ALIGNMENT);
		error.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
		buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
		form.add(name);
		form.add(error);
		form.add(buttons);
		content().add(form, BorderLayout.NORTH);
		SwingUtilities.invokeLater(name::requestFocusInWindow);
	}
}
