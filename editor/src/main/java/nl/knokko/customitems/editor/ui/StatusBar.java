package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Bottom bar: a status message on the left (flashes its color when it changes) and the version on the right. */
public class StatusBar extends JComponent {

	private String message = "Ready";
	private Color messageColor = Theme.SUCCESS;
	private final String version;

	public StatusBar(String version) {
		this.version = version;
		setPreferredSize(new Dimension(100, 26));
	}

	public void setMessage(String message, Color color) {
		this.message = message;
		this.messageColor = color;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		g2.setColor(Theme.SIDEBAR);
		g2.fillRect(0, 0, w, h);
		g2.setColor(Theme.BORDER);
		g2.fillRect(0, 0, w, 1);
		g2.setFont(Theme.body(11.5f));
		FontMetrics fm = g2.getFontMetrics();
		int base = (h - fm.getHeight()) / 2 + fm.getAscent() + 1;
		g2.setColor(messageColor);
		g2.fillOval(12, h / 2 - 3, 6, 6);
		g2.setColor(Theme.TEXT_MUTED);
		g2.drawString(message, 26, base);
		String right = "v" + version;
		g2.drawString(right, w - 12 - fm.stringWidth(right), base);
		g2.dispose();
	}
}
