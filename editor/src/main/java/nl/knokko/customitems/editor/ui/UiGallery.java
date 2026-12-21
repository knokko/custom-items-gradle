package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Visual test sheet of the base components. Run with the main method; used to produce screenshots. */
public class UiGallery {

	public static JComponent build() {
		JPanel root = new JPanel(new BorderLayout());
		root.setBackground(Theme.BG);
		root.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

		JLabel title = new JLabel("Component gallery");
		title.setFont(Theme.title(30f));
		title.setForeground(Theme.TEXT);
		JLabel sub = new JLabel("Design tokens, icons, buttons, fields and cards of the new Editor UI");
		sub.setFont(Theme.body(12f));
		sub.setForeground(Theme.TEXT_MUTED);
		JPanel head = new JPanel(new GridLayout(2, 1, 0, 4));
		head.setOpaque(false);
		head.add(title);
		head.add(sub);
		root.add(head, BorderLayout.NORTH);

		JPanel body = new JPanel();
		body.setOpaque(false);
		body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
		body.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

		body.add(section("Buttons"));
		JPanel buttons = flow();
		buttons.add(new KButton("New item set", Icon.PLUS, KButton.Kind.PRIMARY, null));
		buttons.add(new KButton("Open", Icon.FOLDER, KButton.Kind.SECONDARY, null));
		buttons.add(new KButton("Export", Icon.EXPORT, KButton.Kind.SECONDARY, null));
		buttons.add(new KButton("Settings", Icon.SETTINGS, KButton.Kind.GHOST, null));
		buttons.add(new KButton("Delete", KButton.Kind.DANGER, null));
		KButton disabled = new KButton("Disabled", KButton.Kind.SECONDARY, null);
		disabled.setEnabled(false);
		buttons.add(disabled);
		body.add(buttons);

		body.add(section("Fields"));
		JPanel fields = flow();
		JTextField search = new JTextField("Search items...", 22);
		search.putClientProperty("JTextField.leadingIcon", null);
		fields.add(search);
		fields.add(new JCheckBox("Unbreakable", true));
		fields.add(new JComboBox<>(new String[] {"Diamond sword", "Iron pickaxe", "Wooden shield"}));
		body.add(fields);

		body.add(section("Icons"));
		JPanel icons = flow();
		for (Icon icon : Icon.values()) {
			icons.add(new JComponent() {
				{ setPreferredSize(new Dimension(34, 34)); }
				@Override protected void paintComponent(Graphics g) {
					icon.paint((Graphics2D) g, 5, 5, 24, Theme.ACCENT_ALT);
				}
			});
		}
		body.add(icons);

		body.add(section("Cards"));
		JPanel cards = new JPanel(new GridLayout(2, 3, Theme.SPACE, Theme.SPACE));
		cards.setOpaque(false);
		cards.setAlignmentX(Component.LEFT_ALIGNMENT);
		cards.add(new Card(Icon.ITEM, "Items", "Simple items and tools", Theme.ACCENT, null));
		cards.add(new Card(Icon.SWORD, "Weapons", "Swords, bows, guns", Theme.DANGER, null));
		cards.add(new Card(Icon.PICKAXE, "Tools", "Pickaxes, axes, hoes", Theme.WARNING, null));
		cards.add(new Card(Icon.SHIELD, "Armor", "Helmets to boots", Theme.ACCENT_ALT, null));
		cards.add(new Card(Icon.BLOCK, "Blocks", "Custom blocks and drops", Theme.SUCCESS, null));
		cards.add(new Card(Icon.RECIPE, "Recipes", "Crafting and furnace", Theme.ACCENT, null));
		body.add(cards);

		root.add(body, BorderLayout.CENTER);
		return root;
	}

	private static JPanel flow() {
		JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE, 6));
		p.setOpaque(false);
		p.setAlignmentX(Component.LEFT_ALIGNMENT);
		return p;
	}

	private static JComponent section(String name) {
		JLabel l = new JLabel(name.toUpperCase());
		l.setFont(Theme.bodyBold(11f));
		l.setForeground(Theme.TEXT_MUTED);
		l.setBorder(BorderFactory.createEmptyBorder(14, 0, 2, 0));
		l.setAlignmentX(Component.LEFT_ALIGNMENT);
		return l;
	}

	public static void main(String[] args) {
		Theme.install();
		SwingUtilities.invokeLater(() -> {
			JFrame f = new JFrame("Editor UI gallery");
			f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			f.setContentPane((Container) build());
			f.setSize(1000, 720);
			f.setLocation(0, 0);
			f.setVisible(true);
		});
	}
}
