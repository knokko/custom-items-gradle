package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** A rounded panel with a title that can be collapsed, like the property panels of design tools */
class FormSection extends JPanel {
	private static final int PAD = 22;
	private final int header;
	private final JPanel body;
	private boolean collapsed;

	FormSection(String title, JPanel body, boolean showHeader) {
		super(null);
		header = showHeader ? 52 : PAD - 6;
		this.body = body;
		setOpaque(false);
		add(body);
		setCursor(Cursor.getDefaultCursor());
		addMouseListener(new java.awt.event.MouseAdapter() {
			@Override public void mouseClicked(java.awt.event.MouseEvent e) {
				if (header > 30 && e.getY() < header) {
					collapsed = !collapsed;
					body.setVisible(!collapsed);
					revalidate();
					repaint();
				}
			}
		});
		addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
			@Override public void mouseMoved(java.awt.event.MouseEvent e) {
				setCursor(Cursor.getPredefinedCursor(e.getY() < header ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			}
		});
		this.title = title;
		setLayout(new LayoutManager() {
			@Override public void addLayoutComponent(String name, Component comp) {}
			@Override public void removeLayoutComponent(Component comp) {}
			@Override public Dimension minimumLayoutSize(Container p) { return new Dimension(200, header); }
			@Override public Dimension preferredLayoutSize(Container p) { return new Dimension(200, height(p.getWidth())); }
			@Override public void layoutContainer(Container p) {
				int w = p.getWidth() - 2 * PAD;
				body.setBounds(PAD, header, w, bodyHeight(w));
			}
		});
	}

	private final String title;

	private int bodyHeight(int width) {
		if (collapsed) return 0;
		body.setSize(Math.max(100, width), 1);
		return body.getPreferredSize().height;
	}

	private int height(int width) {
		return header + (collapsed ? 0 : bodyHeight(width - 2 * PAD) + PAD);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		int w = getWidth(), h = getHeight();
		g2.setColor(Theme.SURFACE);
		g2.fillRoundRect(0, 0, w, h, Theme.RADIUS * 2, Theme.RADIUS * 2);
		g2.setColor(Theme.BORDER);
		g2.drawRoundRect(0, 0, w - 1, h - 1, Theme.RADIUS * 2, Theme.RADIUS * 2);
		if (header <= 30) { g2.dispose(); return; }
		g2.setColor(Theme.TEXT);
		g2.setFont(Theme.title(14f));
		FontMetrics fm = g2.getFontMetrics();
		g2.drawString(title, PAD, (header - fm.getHeight()) / 2 + fm.getAscent());
		// chevron
		g2.setColor(Theme.TEXT_MUTED);
		g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		int cx = w - PAD - 6, cy = header / 2;
		if (collapsed) { g2.drawLine(cx - 3, cy - 5, cx + 3, cy); g2.drawLine(cx + 3, cy, cx - 3, cy + 5); }
		else { g2.drawLine(cx - 5, cy - 3, cx, cy + 3); g2.drawLine(cx, cy + 3, cx + 5, cy - 3); }
		g2.dispose();
	}
}
