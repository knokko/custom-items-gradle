package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Ctrl K palette: type to filter all navigation targets and actions, Enter to run, Escape to close. */
public class CommandPalette extends JComponent {

	public record Command(Icon icon, String label, String section, Runnable run) {}

	private static final int WIDTH = 520, ROW = 36, MAX_ROWS = 9;

	private final JTextField field = new JTextField();
	private List<Command> all = new ArrayList<>();
	private final List<Command> shown = new ArrayList<>();
	private int selected;

	public CommandPalette() {
		setLayout(null);
		setVisible(false);
		field.putClientProperty("JTextField.placeholderText", "Type a command or a category...");
		field.setFont(Theme.body(14f));
		add(field);
		field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
			@Override public void insertUpdate(javax.swing.event.DocumentEvent e) { refilter(); }
			@Override public void removeUpdate(javax.swing.event.DocumentEvent e) { refilter(); }
			@Override public void changedUpdate(javax.swing.event.DocumentEvent e) { refilter(); }
		});
		field.addKeyListener(new KeyAdapter() {
			@Override public void keyPressed(KeyEvent e) {
				switch (e.getKeyCode()) {
					case KeyEvent.VK_DOWN -> { move(1); e.consume(); }
					case KeyEvent.VK_UP -> { move(-1); e.consume(); }
					case KeyEvent.VK_ENTER -> { runSelected(); e.consume(); }
					case KeyEvent.VK_ESCAPE -> { close(); e.consume(); }
				}
			}
		});
		addMouseListener(new MouseAdapter() {
			@Override public void mousePressed(MouseEvent e) {
				Rectangle panel = panelBounds();
				if (!panel.contains(e.getPoint())) { close(); return; }
				int row = rowAt(e.getPoint());
				if (row >= 0) { selected = row; runSelected(); }
			}
		});
		addMouseMotionListener(new MouseMotionAdapter() {
			@Override public void mouseMoved(MouseEvent e) {
				int row = rowAt(e.getPoint());
				if (row >= 0 && row != selected) { selected = row; repaint(); }
			}
		});
	}

	public void open(List<Command> commands) {
		all = commands;
		field.setText("");
		refilter();
		setVisible(true);
		doLayout();
		field.requestFocusInWindow();
	}

	public void close() {
		setVisible(false);
	}

	private void move(int delta) {
		if (shown.isEmpty()) return;
		selected = (selected + delta + shown.size()) % shown.size();
		repaint();
	}

	private void runSelected() {
		if (selected < 0 || selected >= shown.size()) return;
		Command c = shown.get(selected);
		close();
		c.run().run();
	}

	private void refilter() {
		String[] words = field.getText().toLowerCase(Locale.ROOT).trim().split("\\s+");
		shown.clear();
		for (Command c : all) {
			String hay = (c.label() + " " + c.section()).toLowerCase(Locale.ROOT);
			boolean ok = true;
			for (String w : words) if (!hay.contains(w)) { ok = false; break; }
			if (ok) shown.add(c);
		}
		selected = 0;
		repaint();
	}

	private Rectangle panelBounds() {
		int rows = Math.max(1, Math.min(MAX_ROWS, shown.size()));
		int h = 52 + rows * ROW + 12;
		return new Rectangle((getWidth() - WIDTH) / 2, Math.max(40, getHeight() / 6), WIDTH, h);
	}

	private int rowAt(Point p) {
		Rectangle b = panelBounds();
		int y = p.y - (b.y + 52);
		if (p.x < b.x || p.x > b.x + b.width || y < 0) return -1;
		int row = y / ROW;
		return row < Math.min(MAX_ROWS, shown.size()) ? row : -1;
	}

	@Override
	public void doLayout() {
		Rectangle b = panelBounds();
		field.setBounds(b.x + 10, b.y + 8, b.width - 20, 36);
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = Theme.smooth(g);
		g2.setColor(new Color(0, 0, 0, 140));
		g2.fillRect(0, 0, getWidth(), getHeight());
		Rectangle b = panelBounds();
		field.setBounds(b.x + 10, b.y + 8, b.width - 20, 36);
		g2.setColor(Theme.SURFACE);
		g2.fillRoundRect(b.x, b.y, b.width, b.height, 16, 16);
		g2.setColor(Theme.BORDER);
		g2.drawRoundRect(b.x, b.y, b.width - 1, b.height - 1, 16, 16);
		g2.setColor(Theme.BORDER);
		g2.fillRect(b.x, b.y + 50, b.width, 1);
		int y = b.y + 52;
		if (shown.isEmpty()) {
			g2.setColor(Theme.TEXT_MUTED);
			g2.setFont(Theme.body(13f));
			g2.drawString("No results", b.x + 20, y + 24);
		}
		for (int i = 0; i < Math.min(MAX_ROWS, shown.size()); i++, y += ROW) {
			Command c = shown.get(i);
			if (i == selected) {
				g2.setColor(Theme.SURFACE_ACTIVE);
				g2.fillRoundRect(b.x + 6, y + 2, b.width - 12, ROW - 4, 10, 10);
			}
			c.icon().paint(g2, b.x + 18, y + (ROW - 18) / 2f, 18, i == selected ? Theme.TEXT : Theme.TEXT_MUTED);
			g2.setFont(Theme.body(13.5f));
			g2.setColor(Theme.TEXT);
			FontMetrics fm = g2.getFontMetrics();
			g2.drawString(c.label(), b.x + 48, y + (ROW - fm.getHeight()) / 2 + fm.getAscent());
			g2.setFont(Theme.body(11.5f));
			g2.setColor(Theme.TEXT_MUTED);
			fm = g2.getFontMetrics();
			g2.drawString(c.section(), b.x + b.width - 20 - fm.stringWidth(c.section()), y + (ROW - fm.getHeight()) / 2 + fm.getAscent());
		}
		g2.dispose();
	}
}
