package nl.knokko.customitems.editor.ui;

import javax.swing.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Smooth 0..1 hover/press transition of a component. All instances share a single timer that only runs while
 * something is animating, so idle windows cost nothing.
 */
public class Hover {

	private static final int STEP = 16;
	private static final List<Hover> ACTIVE = new ArrayList<>();
	private static final Timer TICKER = new Timer(STEP, e -> {
		for (int i = ACTIVE.size() - 1; i >= 0; i--) {
			if (!ACTIVE.get(i).tick()) ACTIVE.remove(i);
		}
		if (ACTIVE.isEmpty()) ((Timer) e.getSource()).stop();
	});

	private final JComponent component;
	private float hover, press;
	private boolean hovered, pressed;

	public Hover(JComponent component) {
		this.component = component;
		component.addMouseListener(new MouseAdapter() {
			@Override public void mouseEntered(MouseEvent e) { hovered = true; start(); }
			@Override public void mouseExited(MouseEvent e) { hovered = false; pressed = false; start(); }
			@Override public void mousePressed(MouseEvent e) { pressed = true; start(); }
			@Override public void mouseReleased(MouseEvent e) { pressed = false; start(); }
		});
	}

	private void start() {
		if (!ACTIVE.contains(this)) ACTIVE.add(this);
		if (!TICKER.isRunning()) TICKER.start();
	}

	/** Advances the animation; returns false when it reached its target */
	private boolean tick() {
		float delta = STEP / (float) Theme.ANIM_MS;
		hover = approach(hover, hovered ? 1f : 0f, delta);
		press = approach(press, pressed ? 1f : 0f, delta * 2);
		component.repaint();
		return hover != (hovered ? 1f : 0f) || press != (pressed ? 1f : 0f);
	}

	private static float approach(float v, float target, float delta) {
		return v < target ? Math.min(target, v + delta) : Math.max(target, v - delta);
	}

	public float hover() { return hover; }

	public float press() { return press; }
}
