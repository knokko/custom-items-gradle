package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.*;

/** A card-layout panel that fades the new view in (a background overlay whose opacity decreases) when it switches. */
public class FadePanel extends JPanel {

	private final CardLayout cards = new CardLayout();
	private float cover;
	private final Timer timer = new Timer(16, e -> {
		cover -= 16f / 160f;
		if (cover <= 0) { cover = 0; ((Timer) e.getSource()).stop(); }
		repaint();
	});

	public FadePanel() {
		setLayout(cards);
		setBackground(Theme.BG);
	}

	public void show(String name) {
		cards.show(this, name);
		cover = 0.85f;
		timer.restart();
	}

	@Override
	protected void paintChildren(Graphics g) {
		super.paintChildren(g);
		if (cover > 0) {
			g.setColor(Theme.alpha(Theme.BG, Math.round(255 * cover)));
			g.fillRect(0, 0, getWidth(), getHeight());
		}
	}
}
