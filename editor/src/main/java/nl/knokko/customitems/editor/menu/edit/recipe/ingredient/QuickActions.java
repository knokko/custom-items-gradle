package nl.knokko.customitems.editor.menu.edit.recipe.ingredient;

import java.util.Map;

/** A component that offers shortcuts (the old hover keys), shown by the editor as a right-click menu */
public interface QuickActions {

	/** Menu entries, in display order */
	Map<String, Runnable> quickActions();
}
