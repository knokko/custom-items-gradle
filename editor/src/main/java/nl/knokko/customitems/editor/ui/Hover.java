package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.event.*;

/** Tracks a smooth 0..1 hover/press transition for a component and repaints it while it animates. */
public class Hover {

	private final JComponent component;
	private float hover, press;
	private boolean hovered, pressed;
	private final Timer timer;

	public Hover(JComponent component) {
		this.component = component;
		int step = 16;
		timer = new Timer(step, e -> {
			float delta = step / (float) Theme.ANIM_MS;
			hover = approach(hover, hovered ? 1f : 0f, delta);
			press = approach(press, pressed ? 1f : 0f, delta * 2);
			component.repaint();
			if (hover == (hovered ? 1f : 0f) && press == (pressed ? 1f : 0f)) ((Timer) e.getSource()).stop();
		});
		component.addMouseListener(new MouseAdapter() {
			@Override public void mouseEntered(MouseEvent e) { hovered = true; start(); }
			@Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; start(); }
			@Override public void mousePressed(MouseEvent e) { pressed = true; start(); }
			@Override public void mouseReleased(MouseEvent e) { pressed = false; start(); }
		});
	}

	private static float approach(float v, float target, float delta) {
		return v < target ? Math.min(target, v + delta) : Math.max(target, v - delta);
	}

	private void start() {
		if (!timer.isRunning()) timer.start();
	}

	public float hover() { return hover; }

	public float press() { return press; }
}
