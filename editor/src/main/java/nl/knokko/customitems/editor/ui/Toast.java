package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** Short message that slides in at the bottom right, stays a moment and fades out. Lives in the frame's layered pane. */
public class Toast extends JComponent {

	private String message = "";
	private Color color = Theme.SUCCESS;
	private long start;
	private final Timer timer = new Timer(16, e -> {
		if (elapsed() > 3000) { setVisible(false); ((Timer) e.getSource()).stop(); }
		repaint();
	});

	public Toast() {
		setVisible(false);
	}

	private long elapsed() {
		return System.currentTimeMillis() - start;
	}

	public void show(String message, Color color) {
		this.message = message;
		this.color = color;
		start = System.currentTimeMillis();
		setVisible(true);
		timer.restart();
	}

	/** Positions the toast in the bottom right corner of the given area */
	public void place(int areaWidth, int areaHeight) {
		FontMetrics fm = getFontMetrics(Theme.body(13f));
		int w = Math.min(areaWidth - 24, fm.stringWidth(message) + 56), h = 44;
		setBounds(areaWidth - w - 20, areaHeight - h - 44, w, h + 12);
	}

	@Override
	protected void paintComponent(Graphics g) {
		long t = elapsed();
		float in = Math.min(1f, t / 180f), out = t > 2600 ? Math.max(0f, 1f - (t - 2600) / 400f) : 1f;
		float alpha = in * out;
		Graphics2D g2 = Theme.smooth(g);
		g2.setComposite(AlphaComposite.SrcOver.derive(alpha));
		int slide = Math.round((1f - in) * 14);
		int w = getWidth(), h = 44, y = 6 + slide;
		g2.setColor(Theme.SURFACE_ACTIVE);
		g2.fillRoundRect(0, y, w, h, 12, 12);
		g2.setColor(Theme.BORDER);
		g2.drawRoundRect(0, y, w - 1, h - 1, 12, 12);
		g2.setColor(color);
		g2.fillRoundRect(12, y + 14, 4, h - 28, 4, 4);
		g2.setColor(Theme.TEXT);
		g2.setFont(Theme.body(13f));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(message, 28, y + (h - fm.getHeight()) / 2 + fm.getAscent());
		g2.dispose();
	}
}
