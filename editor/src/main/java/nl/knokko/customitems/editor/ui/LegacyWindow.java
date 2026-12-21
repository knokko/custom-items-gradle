package nl.knokko.customitems.editor.ui;

import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.window.AWTGuiWindow;

import java.util.function.Consumer;

/**
 * Hosts the not-yet-migrated screens (written for the old gui library) inside the new shell. It reports every screen
 * change to the shell, so the shell can decide whether to show its own views or this panel.
 */
public class LegacyWindow extends AWTGuiWindow {

	private final Consumer<GuiComponent> onScreenChange;

	public LegacyWindow(Consumer<GuiComponent> onScreenChange) {
		this.onScreenChange = onScreenChange;
	}

	@Override
	public void setMainComponent(GuiComponent component) {
		super.setMainComponent(component);
		onScreenChange.accept(component);
	}
}
