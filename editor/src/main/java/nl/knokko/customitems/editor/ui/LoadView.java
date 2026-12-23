package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.main.LoadMenu;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.DateFormat;
import java.util.Date;
import java.util.function.Consumer;

/** Native "Edit item set" screen: one card per saved item set, newest first. */
public class LoadView extends FormPage {

	public LoadView(LoadMenu menu, Consumer<String> showError) {
		super("Edit item set", "Pick an item set to open.", actions(
				new KButton("Back", Icon.BACK, KButton.Kind.GHOST, menu::cancel),
				new KButton("Load back-up", Icon.PACK, KButton.Kind.SECONDARY, menu::openBackups),
				new KButton("Open folder", Icon.FOLDER, KButton.Kind.SECONDARY, () -> {
					try {
						Desktop.getDesktop().open(nl.knokko.customitems.editor.EditorFileManager.FOLDER);
					} catch (Exception e) {
						showError.accept("Couldn't open the folder: " + e.getLocalizedMessage());
					}
				})
		));
		ResponsiveGrid grid = new ResponsiveGrid();
		File[] saves = LoadMenu.listSaves();
		DateFormat format = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT);
		for (File file : saves) {
			String name = file.getName().substring(0, file.getName().length() - 5);
			String info = format.format(new Date(file.lastModified())) + "  -  " + Math.max(1, file.length() / 1024) + " KB";
			grid.add(new Card(Icon.ITEM, name, info, () -> {
				String error = menu.loadFile(file);
				if (error != null) showError.accept(error);
			}));
		}
		JPanel body = new JPanel(new BorderLayout());
		body.setOpaque(false);
		body.add(grid, BorderLayout.CENTER);
		if (saves.length == 0) {
			JLabel empty = new JLabel("No item sets yet. Create one with New item set.", SwingConstants.CENTER);
			empty.setFont(Theme.body(13f));
			empty.setForeground(Theme.TEXT_MUTED);
			empty.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
			body.add(empty, BorderLayout.SOUTH);
		}
		content().add(body, BorderLayout.CENTER);
	}
}
