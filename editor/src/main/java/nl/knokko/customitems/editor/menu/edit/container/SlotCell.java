package nl.knokko.customitems.editor.menu.edit.container;

/** A slot of a container (or of one of its recipes) that the native editor can show as a cell of a grid */
public interface SlotCell {

	/** The kind of the slot, like "input" or "storage" */
	String cellTitle();

	/** Details about the slot, like its name or what it displays */
	String cellDetail();

	/** Starts editing this slot */
	void open();

	/** False for slots that only take space in the grid */
	default boolean isEditable() { return true; }

	default boolean canCopy() { return false; }

	default void copy() {}

	default void paste() {}
}
