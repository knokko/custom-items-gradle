package nl.knokko.customitems.editor.menu.edit.recipe.ingredient;

import nl.knokko.customitems.editor.menu.edit.CollectionSelect;
import nl.knokko.customitems.editor.menu.edit.EditProps;
import nl.knokko.customitems.editor.menu.edit.EnumSelect;
import nl.knokko.customitems.editor.menu.edit.recipe.result.ChooseDataVanillaResult;
import nl.knokko.customitems.item.VMaterial;
import nl.knokko.customitems.itemset.ItemSet;
import nl.knokko.customitems.recipe.KciShapedRecipe;
import nl.knokko.customitems.recipe.ingredient.*;
import nl.knokko.gui.component.GuiComponent;
import nl.knokko.gui.component.text.dynamic.DynamicTextButton;

import java.util.LinkedHashMap;
import java.util.Map;

public class IngredientComponent extends DynamicTextButton implements QuickActions {

	private final KciShapedRecipe recipe;
	private final int x, y;
	private final GuiComponent menu;
	private final String emptyText;
	private final ItemSet set;

	public IngredientComponent(
            KciShapedRecipe recipe, int x, int y,
            String emptyText, GuiComponent menu, ItemSet set) {
		super(recipe.getIngredientAt(x, y).toString(emptyText), EditProps.BUTTON, EditProps.HOVER, null);
		this.clickAction = () -> {
			state.getWindow().setMainComponent(new EditIngredient(
					menu, this::setIngredient, recipe.getIngredientAt(x, y), true, set
			));
		};
		this.recipe = recipe;
		this.x = x;
		this.y = y;
		this.emptyText = emptyText;
		this.menu = menu;
		this.set = set;
	}

	public void setIngredient(KciIngredient newIngredient) {
		recipe.setIngredientAt(x, y, newIngredient);
		setText(newIngredient.toString(emptyText));
	}

	private void pickVanilla() {
		state.getWindow().setMainComponent(new EnumSelect<>(VMaterial.class, vanillaMaterial -> {
			setIngredient(SimpleVanillaIngredient.createQuick(vanillaMaterial, 1));
		}, candidateMaterial -> true, menu));
	}

	private void pickCustom() {
		state.getWindow().setMainComponent(new CollectionSelect<>(set.items.references(), customItem -> {
			setIngredient(CustomItemIngredient.createQuick(customItem, 1));
		}, candidateItem -> true, itemRef -> itemRef.get().getName(), menu, false));
	}

	private void pickData() {
		state.getWindow().setMainComponent(new ChooseDataVanillaResult(menu, true, dataResult -> {
			setIngredient(DataVanillaIngredient.createQuick(
					dataResult.getMaterial(), dataResult.getDataValue(), dataResult.getAmount()
			));
		}));
	}

	@Override
	public Map<String, Runnable> quickActions() {
		Map<String, Runnable> actions = new LinkedHashMap<>();
		actions.put("Vanilla material", this::pickVanilla);
		actions.put("Custom item", this::pickCustom);
		actions.put("Vanilla item with data value", this::pickData);
		actions.put("Empty this cell", () -> setIngredient(new NoIngredient()));
		return actions;
	}

	@Override
	public void keyPressed(char character) {
		if (!state.isMouseOver()) return;
		switch (character) {
			case 'v' -> pickVanilla();
			case 'c' -> pickCustom();
			case 'd' -> pickData();
			case 'e' -> setIngredient(new NoIngredient());
			default -> {}
		}
	}
}
