package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.commandhelp.CommandBlockHelpOverview;
import nl.knokko.customitems.editor.menu.edit.EditMenu;
import nl.knokko.customitems.editor.menu.edit.Picker;
import nl.knokko.customitems.editor.menu.edit.collection.DedicatedCollectionEdit;
import nl.knokko.customitems.editor.menu.main.CombineMenu;
import nl.knokko.customitems.editor.menu.main.CreateMenu;
import nl.knokko.customitems.editor.menu.main.LoadMenu;
import nl.knokko.customitems.editor.menu.main.MainMenu;
import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.menu.GuiMenu;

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
	private final FadePanel content = new FadePanel();
	private final Toast toast = new Toast();
	private final JPanel sidebarHolder = new JPanel(new CardLayout());
	private final Sidebar sidebar = new Sidebar();
	private Sidebar workspaceSidebar;
	private boolean compactSidebar;
	private EditMenu project;
	private NavButton navOverview, navActive;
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
					notify("Discord invite link copied to the clipboard", Theme.ACCENT);
				},
				() -> openWebpage(TUTORIAL)
		), "home");
		content.add(legacyPanel, "legacy");

		sidebar.addItem(Icon.SEARCH, "Search  (Ctrl K)", this::openPalette);
		sidebar.addSection("Workspace");
		navHome = sidebar.addItem(Icon.HOME, "Home", this::showHome);
		navCreate = sidebar.addItem(Icon.PLUS, "New item set", () -> openLegacy(CreateMenu.INSTANCE));
		navEdit = sidebar.addItem(Icon.FOLDER, "Edit item set", () -> openLegacy(LoadMenu.INSTANCE));
		navCombine = sidebar.addItem(Icon.MERGE, "Combine item sets", () -> openLegacy(CombineMenu.getInstance()));
		sidebar.addSection("Help");
		sidebar.addItem(Icon.LINK, "Discord server", () -> openWebpage(DISCORD));
		sidebar.addItem(Icon.TEXTURE, "Tutorial", () -> openWebpage(TUTORIAL));
		sidebar.addFooterItem(Icon.EXIT, "Exit editor", this::exit);

		JPanel root = new JPanel(new BorderLayout());
		sidebarHolder.add(sidebar, "home");
		root.add(sidebarHolder, BorderLayout.WEST);
		root.add(content, BorderLayout.CENTER);
		root.add(status, BorderLayout.SOUTH);
		frame.setContentPane(root);
		root.addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override public void componentResized(java.awt.event.ComponentEvent e) {
				compactSidebar = root.getWidth() < 980;
				sidebar.setCompact(compactSidebar);
				if (workspaceSidebar != null) workspaceSidebar.setCompact(compactSidebar);
			}
		});

		frame.getLayeredPane().add(palette, JLayeredPane.POPUP_LAYER);
		frame.getLayeredPane().add(toast, JLayeredPane.POPUP_LAYER);
		frame.getLayeredPane().addComponentListener(new java.awt.event.ComponentAdapter() {
			@Override public void componentResized(java.awt.event.ComponentEvent e) {
				palette.setBounds(0, 0, frame.getLayeredPane().getWidth(), frame.getLayeredPane().getHeight());
			}
		});
		JRootPane rootPane = frame.getRootPane();
		rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
				KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_K, java.awt.event.InputEvent.CTRL_DOWN_MASK), "palette");
		rootPane.getActionMap().put("palette", new AbstractAction() {
			@Override public void actionPerformed(java.awt.event.ActionEvent e) { openPalette(); }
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
		// Its screens may do work in update() (the export progress screen moves on from there), also when they are
		// shown as native forms; only drawing is skipped when the panel is hidden
		new Timer(1000 / 30, e -> {
			if (!legacy.isOpen() || legacy.getMainComponent() == null) return;
			legacy.update();
			if (legacyPanel.isShowing()) legacy.render();
		}).start();
	}

	public LegacyWindow getLegacyWindow() {
		return legacy;
	}

	public void show() {
		frame.setVisible(true);
	}

	public void showHome() {
		content.show("home");
		((CardLayout) sidebarHolder.getLayout()).show(sidebarHolder, "home");
		select(navHome);
		status.setMessage("Ready", Theme.SUCCESS);
	}

	/** Shows a legacy screen */
	public void openLegacy(GuiComponent component) {
		legacy.setMainComponent(component);
	}

	private void onLegacyScreen(GuiComponent component) {
		if (!(component instanceof Picker)) palette.close(); // a chooser never outlives the screen it was opened for
		if (component instanceof EditMenu menu) {
			enterProject(menu);
			content.show("workspace");
			select(navOverview);
			status.setMessage("Editing " + menu.getFileName(), Theme.ACCENT);
			return;
		}
		boolean entryScreen = component == MainMenu.INSTANCE || component == CreateMenu.INSTANCE
				|| component == LoadMenu.INSTANCE || component == CombineMenu.getInstance();
		if (entryScreen) leaveProject();
		if (component == MainMenu.INSTANCE) {
			showHome();
			return;
		}
		if (component == LoadMenu.INSTANCE || component == CreateMenu.INSTANCE) {
			showEntry(component);
			return;
		}
		if (component instanceof DedicatedCollectionEdit<?, ?> collection) {
			showCollection(collection);
			return;
		}
		if (component instanceof Picker picker) {
			// a choice is made in place, over the screen that asked for it, instead of in a screen of its own
			openPicker(picker);
			return;
		}
		if (component instanceof GuiMenu menu && LegacyForm.supports(menu)) {
			try {
				showForm(menu);
				return;
			} catch (RuntimeException broken) {
				// never leave the user without a working screen: use the old rendering instead
				broken.printStackTrace();
			}
		}
		if (component instanceof GuiMenu) System.err.println("Legacy rendering for " + component.getClass().getName());
		content.show("legacy");
		if (project == null) {
			((CardLayout) sidebarHolder.getLayout()).show(sidebarHolder, "home");
			if (component == CreateMenu.INSTANCE) select(navCreate);
			else if (component == LoadMenu.INSTANCE) select(navEdit);
			else if (component == CombineMenu.getInstance()) select(navCombine);
			else select(null);
			status.setMessage("Working", Theme.ACCENT);
		} else {
			// a sub-screen of the open project: keep the workspace sidebar, with the entry that led here selected
			select(navActive);
			status.setMessage("Editing " + project.getFileName(), Theme.ACCENT);
		}
		legacyPanel.requestFocusInWindow();
	}

	private JComponent collectionView, entryView, formView;

	private void showForm(GuiMenu menu) {
		if (formView != null) content.remove(formView);
		formView = new LegacyForm(menu);
		content.add(formView, "form");
		content.show("form");
		content.revalidate();
		if (project == null) ((CardLayout) sidebarHolder.getLayout()).show(sidebarHolder, "home");
		select(project == null ? null : navActive);
		status.setMessage(project != null ? "Editing " + project.getFileName() : "Working", Theme.ACCENT);
	}

	private void showEntry(GuiComponent component) {
		if (entryView != null) content.remove(entryView);
		java.util.function.Consumer<String> error = text -> notify(text, Theme.DANGER);
		entryView = component == LoadMenu.INSTANCE ? new LoadView(LoadMenu.INSTANCE, error) : new CreateView(CreateMenu.INSTANCE, error);
		content.add(entryView, "entry");
		content.show("entry");
		content.revalidate();
		((CardLayout) sidebarHolder.getLayout()).show(sidebarHolder, "home");
		select(component == LoadMenu.INSTANCE ? navEdit : navCreate);
		status.setMessage("Working", Theme.ACCENT);
	}

	private void showCollection(DedicatedCollectionEdit<?, ?> collection) {
		if (collectionView != null) content.remove(collectionView);
		collectionView = new CollectionView(titleOf(collection), collection, error -> notify(error, Theme.DANGER));
		content.add(collectionView, "collection");
		content.show("collection");
		content.revalidate();
		select(navActive);
		status.setMessage(project != null ? "Editing " + project.getFileName() : "Working", Theme.ACCENT);
		if (!collection.lastError().isEmpty()) status.setMessage(collection.lastError(), Theme.DANGER);
	}

	/** "MobDropCollectionEdit" becomes "Mob Drops" */
	private static String titleOf(Object screen) {
		String name = screen.getClass().getSimpleName().replace("CollectionEdit", "").replace("Dedicated", "");
		if (name.isEmpty()) name = "Collection";
		String spaced = name.replaceAll("([a-z])([A-Z])", "$1 $2");
		return spaced.endsWith("s") ? spaced : spaced + "s";
	}

	private void leaveProject() {
		project = null;
		if (workspaceSidebar != null) sidebarHolder.remove(workspaceSidebar);
		workspaceSidebar = null;
		if (workspaceView != null) content.remove(workspaceView);
		workspaceView = null;
	}

	private JComponent workspaceView;
	private final CommandPalette palette = new CommandPalette();

	/** Builds the sidebar and the overview for a newly opened project (or refreshes the counts) */
	private void enterProject(EditMenu menu) {
		if (workspaceView != null) content.remove(workspaceView);
		if (project != menu) {
			if (workspaceSidebar != null) sidebarHolder.remove(workspaceSidebar);
			project = menu;
			workspaceSidebar = buildWorkspaceSidebar(menu);
			sidebarHolder.add(workspaceSidebar, "workspace");
		}
		workspaceView = new WorkspaceView(menu.getFileName(), Workspace.categories(menu), () -> saveProject(), menu::openExport);
		content.add(workspaceView, "workspace");
		((CardLayout) sidebarHolder.getLayout()).show(sidebarHolder, "workspace");
		content.revalidate();
	}

	private Sidebar buildWorkspaceSidebar(EditMenu menu) {
		Sidebar bar = new Sidebar();
		bar.addItem(Icon.SEARCH, "Search  (Ctrl K)", this::openPalette);
		bar.addCaption(menu.getFileName());
		navOverview = bar.addItem(Icon.HOME, "Overview", () -> { navActive = navOverview; legacy.setMainComponent(menu); });
		String group = null;
		for (Workspace.Category c : Workspace.categories(menu)) {
			if (!c.group().equals(group)) {
				group = c.group();
				bar.addSection(group);
			}
			NavButton[] self = new NavButton[1];
			self[0] = bar.addItem(c.icon(), c.label(), () -> { navActive = self[0]; c.open().run(); });
		}
		bar.addFooterSection("Project");
		bar.addFooterItem(Icon.SAVE, "Save", this::saveProject);
		NavButton export = bar.addFooterItem(Icon.EXPORT, "Export...", null);
		export.setAction(() -> { navActive = export; menu.openExport(); });
		NavButton wiki = bar.addFooterItem(Icon.LINK, "Generate wiki", null);
		wiki.setAction(() -> {
			navActive = wiki;
			String error = menu.generateWiki();
			if (error != null) status.setMessage(error, Theme.DANGER);
		});
		bar.addFooterItem(Icon.CHECK, "Save and close", () -> {
			String error = menu.save();
			if (error == null) menu.close(); else status.setMessage(error, Theme.DANGER);
		});
		bar.addFooterItem(Icon.EXIT, "Close without saving", menu::close);
		navActive = navOverview;
		bar.setCompact(compactSidebar); // after adding the entries, so that they all adapt
		return bar;
	}

	private void openPicker(Picker picker) {
		palette.setBounds(0, 0, frame.getLayeredPane().getWidth(), frame.getLayeredPane().getHeight());
		java.util.List<CommandPalette.Command> commands = new java.util.ArrayList<>();
		Runnable reset = picker.reset();
		if (reset != null) commands.add(new CommandPalette.Command(Icon.TRASH, "None (clear the choice)", "Reset", reset));
		for (Picker.Choice choice : picker.choices()) {
			commands.add(new CommandPalette.Command(Icon.ITEM, choice.image(), choice.label(), "", choice.pick()));
		}
		palette.open(commands, "Search...", picker::cancel);
	}

	public void openPalette() {
		palette.setBounds(0, 0, frame.getLayeredPane().getWidth(), frame.getLayeredPane().getHeight());
		java.util.List<CommandPalette.Command> commands = new java.util.ArrayList<>();
		if (project != null) {
			for (Workspace.Category c : Workspace.categories(project)) {
				commands.add(new CommandPalette.Command(c.icon(), c.label(), "Open category", () -> { navActive = null; c.open().run(); }));
			}
			commands.add(new CommandPalette.Command(Icon.HOME, "Project overview", "Project", () -> legacy.setMainComponent(project)));
			commands.add(new CommandPalette.Command(Icon.SAVE, "Save", "Project", this::saveProject));
			commands.add(new CommandPalette.Command(Icon.EXPORT, "Export...", "Project", project::openExport));
			commands.add(new CommandPalette.Command(Icon.CHECK, "Save and close", "Project", () -> {
				String error = project.save();
				if (error == null) project.close(); else status.setMessage(error, Theme.DANGER);
			}));
			commands.add(new CommandPalette.Command(Icon.EXIT, "Close without saving", "Project", project::close));
		} else {
			commands.add(new CommandPalette.Command(Icon.HOME, "Home", "Navigate", this::showHome));
			commands.add(new CommandPalette.Command(Icon.PLUS, "New item set", "Navigate", () -> openLegacy(CreateMenu.INSTANCE)));
			commands.add(new CommandPalette.Command(Icon.FOLDER, "Edit item set", "Navigate", () -> openLegacy(LoadMenu.INSTANCE)));
			commands.add(new CommandPalette.Command(Icon.MERGE, "Combine item sets", "Navigate", () -> openLegacy(CombineMenu.getInstance())));
		}
		commands.add(new CommandPalette.Command(Icon.LINK, "Discord server", "Help", () -> openWebpage(DISCORD)));
		commands.add(new CommandPalette.Command(Icon.TEXTURE, "Tutorial", "Help", () -> openWebpage(TUTORIAL)));
		commands.add(new CommandPalette.Command(Icon.EXIT, "Exit editor", "Application", this::exit));
		palette.open(commands);
	}

	/** Shows feedback in the status bar and as a toast */
	private void notify(String message, Color color) {
		status.setMessage(message, color);
		toast.show(message, color);
		toast.place(frame.getLayeredPane().getWidth(), frame.getLayeredPane().getHeight());
	}

	private void saveProject() {
		if (project == null) return;
		String error = project.save();
		if (error == null) notify("Saved " + project.getFileName(), Theme.SUCCESS);
		else notify("Save failed: " + error, Theme.DANGER);
	}

	private void select(NavButton selected) {
		for (NavButton b : new NavButton[] {navHome, navCreate, navEdit, navCombine}) b.setSelected(b == selected);
		if (workspaceSidebar != null) workspaceSidebar.selectOnly(selected);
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
