package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.commandhelp.CommandBlockHelpOverview;
import nl.knokko.customitems.editor.menu.edit.EditMenu;
import nl.knokko.customitems.editor.menu.main.CombineMenu;
import nl.knokko.customitems.editor.menu.main.CreateMenu;
import nl.knokko.customitems.editor.menu.main.LoadMenu;
import nl.knokko.customitems.editor.menu.main.MainMenu;
import nl.knokko.gui.component.GuiComponent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

import static nl.knokko.customitems.editor.util.HelpButtons.openWebpage;

/**
 * Main window of the new Editor: sidebar, content area and status bar. The content area shows either a native view
 * (like the home screen) or the legacy panel that hosts screens that were not migrated yet.
 */
public class EditorShell {

	private static final String DISCORD = "https://discordapp.com/invite/bmF3Zvu";
	private static final String TUTORIAL = "https://knokko.github.io/custom%20items/tutorials/basic%20tools.html";

	private final JFrame frame = new JFrame();
	private final CardLayout cards = new CardLayout();
	private final JPanel content = new JPanel(cards);
	private final Sidebar sidebar = new Sidebar();
	private final StatusBar status;
	private final LegacyWindow legacy;
	private final JPanel legacyPanel;
	private NavButton navHome, navCreate, navEdit, navCombine;

	public EditorShell(String version, BufferedImage icon) {
		status = new StatusBar(version);
		legacy = new LegacyWindow(this::onLegacyScreen);
		legacyPanel = legacy.openEmbedded(this::exit);

		content.setBackground(Theme.BG);
		content.add(new HomeView(
				() -> openLegacy(CreateMenu.INSTANCE),
				() -> openLegacy(LoadMenu.INSTANCE),
				() -> openLegacy(CombineMenu.getInstance()),
				() -> openWebpage(DISCORD),
				() -> {
					CommandBlockHelpOverview.setClipboard(DISCORD);
					status.setMessage("Discord invite link copied to the clipboard", Theme.ACCENT);
				},
				() -> openWebpage(TUTORIAL)
		), "home");
		content.add(legacyPanel, "legacy");

		sidebar.addSection("Workspace");
		navHome = sidebar.addItem(Icon.HOME, "Home", this::showHome);
		navCreate = sidebar.addItem(Icon.PLUS, "New item set", () -> openLegacy(CreateMenu.INSTANCE));
		navEdit = sidebar.addItem(Icon.FOLDER, "Edit item set", () -> openLegacy(LoadMenu.INSTANCE));
		navCombine = sidebar.addItem(Icon.MERGE, "Combine item sets", () -> openLegacy(CombineMenu.getInstance()));
		sidebar.addSection("Help");
		sidebar.addItem(Icon.LINK, "Discord server", () -> openWebpage(DISCORD));
		sidebar.addItem(Icon.TEXTURE, "Tutorial", () -> openWebpage(TUTORIAL));
		sidebar.addFiller();
		sidebar.addItem(Icon.EXIT, "Exit editor", this::exit);
		sidebar.add(Box.createVerticalStrut(10));

		JPanel root = new JPanel(new BorderLayout());
		root.add(sidebar, BorderLayout.WEST);
		root.add(content, BorderLayout.CENTER);
		root.add(status, BorderLayout.SOUTH);
		frame.setContentPane(root);
		root.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override public void componentResized(java.awt.event.ComponentEvent e) {
				sidebar.setCompact(root.getWidth() < 980);
			}
		});

		frame.setTitle("Custom Items Editor " + version);
		if (icon != null) frame.setIconImage(icon);
		frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
		frame.addWindowListener(new WindowAdapter() {
			@Override public void windowClosing(WindowEvent e) { onCloseRequested(); }
		});
		frame.setMinimumSize(new Dimension(560, 420));
		frame.setSize(1280, 800);
		String forcedSize = System.getProperty("kci.window"); // for screenshots/tests, like 800x600
		if (forcedSize != null) {
			String[] parts = forcedSize.split("x");
			frame.setSize(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
			frame.setLocation(0, 0);
		} else {
			frame.setLocationRelativeTo(null);
			frame.setExtendedState(Frame.MAXIMIZED_BOTH);
		}

		// Drives the legacy window: it was designed around its own game loop
		new Timer(1000 / 30, e -> {
			if (legacyPanel.isShowing()) {
				legacy.update();
				legacy.render();
			}
		}).start();
	}

	public LegacyWindow getLegacyWindow() {
		return legacy;
	}

	public void show() {
		frame.setVisible(true);
	}

	public void showHome() {
		cards.show(content, "home");
		sidebar.setVisible(true);
		select(navHome);
		status.setMessage("Ready", Theme.SUCCESS);
	}

	/** Shows a legacy screen */
	public void openLegacy(GuiComponent component) {
		legacy.setMainComponent(component);
	}

	private void onLegacyScreen(GuiComponent component) {
		if (component == MainMenu.INSTANCE) {
			showHome();
			return;
		}
		cards.show(content, "legacy");
		// The old editing screens use the whole window, so the sidebar gets out of the way there
		sidebar.setVisible(!(component instanceof EditMenu));
		if (component == CreateMenu.INSTANCE) select(navCreate);
		else if (component == LoadMenu.INSTANCE) select(navEdit);
		else if (component == CombineMenu.getInstance()) select(navCombine);
		else select(null);
		status.setMessage(component instanceof EditMenu ? "Editing item set" : "Working", Theme.ACCENT);
		legacyPanel.requestFocusInWindow();
	}

	private void select(NavButton selected) {
		for (NavButton b : new NavButton[] {navHome, navCreate, navEdit, navCombine}) b.setSelected(b == selected);
	}

	private void onCloseRequested() {
		var factory = legacy.getWindowCloseComponent();
		if (factory != null) {
			legacy.setMainComponent(factory.apply(legacy.getMainComponent()));
		} else {
			exit();
		}
	}

	public void exit() {
		frame.dispose();
		System.exit(0);
	}
}
