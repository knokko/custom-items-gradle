package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.text.TextEditField;

/** Live preview of the item being edited: sprite of its type, display name and internal name */
class ItemPreview extends JComponent {
	private String title = "", subtitle = "";
	private java.awt.image.BufferedImage sprite = PixelArt.get("gem");

	ItemPreview(TextEditField name, TextEditField display, GuiComponent type, List<Runnable> syncs) {
		setPreferredSize(new Dimension(100, 76));
		Runnable update = () -> {
			String shown = display != null ? display.getText().replaceAll("&[0-9a-fk-or]", "") : "";
			String internal = name != null ? name.getText() : "";
			String kind = type != null ? FormWidgets.textOf(type) : "";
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
