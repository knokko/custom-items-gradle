package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** A red box with the message of what is wrong in a form; invisible while there is nothing to report. */
class ErrorBanner extends JPanel {

	private final JTextArea area = new JTextArea();
	private String text = "";

	ErrorBanner() {
		setLayout(new BorderLayout());
		setOpaque(false);
		setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
		area.setEditable(false);
		area.setFocusable(false);
		area.setOpaque(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setFont(Theme.bodyBold(13f));
		area.setForeground(Theme.mix(Theme.DANGER, Color.WHITE, 0.35f));
		add(area, BorderLayout.CENTER);
		setVisible(false);
	}

	String text() {
		return text;
	}

	void show(String message) {
		text = message;
		area.setText(message);
		setVisible(!message.isEmpty());
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Theme.smooth(g0);
		g.setColor(Theme.mix(Theme.SURFACE, Theme.DANGER, 0.16f));
		g.fillRoundRect(0, 0, getWidth(), getHeight() - 8, Theme.RADIUS, Theme.RADIUS);
		g.setColor(Theme.mix(Theme.BORDER, Theme.DANGER, 0.6f));
		g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 9, Theme.RADIUS, Theme.RADIUS);
		g.dispose();
	}

	@Override
	public Dimension getPreferredSize() {
		Dimension d = super.getPreferredSize();
		return new Dimension(d.width, d.height + 8); // room below the box
	}
}
