package nl.knokko.customitems.editor.menu.edit;

import nl.knokko.customitems.item.KciItem;
import nl.knokko.customitems.texture.KciTexture;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Supplier;

/** A screen that lets the user pick one of several choices; the native UI shows these as a searchable grid. */
public interface Picker {

	record Choice(String label, BufferedImage image, Runnable pick) {}

	List<Choice> choices();

	/** Leaves the screen without choosing anything */
	void cancel();

	/** Clears the current choice and leaves the screen, or null when clearing is not allowed */
	default Runnable reset() {
		return null;
	}

	/** The image that represents a choice (a texture, or the texture of an item), or null */
	static BufferedImage thumbnail(Object choice) {
		try {
			Object value = choice instanceof Supplier<?> supplier ? supplier.get() : choice;
			if (value instanceof KciTexture texture) return texture.getImage();
			if (value instanceof KciItem item && item.getTexture() != null) return item.getTexture().getImage();
		} catch (RuntimeException ignored) {
			// not every reference can be resolved; those choices simply have no thumbnail
		}
		return null;
	}
}
