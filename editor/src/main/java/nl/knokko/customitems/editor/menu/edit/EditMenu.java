package nl.knokko.customitems.editor.menu.edit;

import nl.knokko.customitems.editor.EditorFileManager;
import nl.knokko.customitems.editor.menu.edit.block.BlockCollectionEdit;
import nl.knokko.customitems.editor.menu.edit.container.ContainerPortal;
import nl.knokko.customitems.editor.menu.edit.drops.DropsMenu;
import nl.knokko.customitems.editor.menu.edit.export.ExportMenu;
import nl.knokko.customitems.editor.menu.edit.item.ItemCollectionEdit;
import nl.knokko.customitems.editor.menu.edit.misc.CombinedResourcepackCollectionEdit;
import nl.knokko.customitems.editor.menu.edit.projectile.ProjectilePortal;
import nl.knokko.customitems.editor.menu.edit.recipe.RecipePortal;
import nl.knokko.customitems.editor.menu.edit.sound.SoundTypeCollectionEdit;
import nl.knokko.customitems.editor.menu.edit.texture.TextureCollectionEdit;
import nl.knokko.customitems.editor.menu.edit.worldgen.WorldGenerationPortal;
import nl.knokko.customitems.editor.menu.main.MainMenu;
import nl.knokko.customitems.editor.util.HelpButtons;
import nl.knokko.customitems.editor.wiki.WikiGenerator;
import nl.knokko.customitems.itemset.ItemSet;
import nl.knokko.gui.color.GuiColor;
import nl.knokko.gui.component.menu.GuiMenu;
import nl.knokko.gui.component.text.dynamic.DynamicTextButton;
import nl.knokko.gui.component.text.dynamic.DynamicTextComponent;

import java.io.File;
import java.io.IOException;

import static nl.knokko.customitems.editor.menu.edit.EditProps.*;

public class EditMenu extends GuiMenu {

	protected final ItemSet set;
	protected final String fileName;

	protected final DynamicTextComponent errorComponent;

	public EditMenu(ItemSet set, String fileName) {
		this.set = set;
		this.fileName = fileName;
		errorComponent = new DynamicTextComponent("", EditProps.ERROR);
	}

	@Override
	public void init() {
		super.init();
		errorComponent.setText("");
		state.getWindow().setWindowCloseComponent(oldComponent -> new ConfirmQuitMenu(
				oldComponent, set, fileName
		));
	}

	public ItemSet getSet() {
		return set;
	}

	@Override
	public GuiColor getBackgroundColor() {
		return EditProps.BACKGROUND;
	}

	protected void setError(String error) {
		errorComponent.setProperties(EditProps.ERROR);
		errorComponent.setText(error);
	}

	protected void setInfo(String info) {
		errorComponent.setProperties(EditProps.LABEL);
		errorComponent.setText(info);
	}

	public String getFileName() {
		return fileName;
	}

	/** Saves the item set and creates a back-up. Returns null on success, or the error message on failure. */
	public String save() {
		try {
			EditorFileManager.saveAndBackUp(this.set, fileName);
			return null;
		} catch (IOException io) {
			return io.getLocalizedMessage();
		}
	}

	/** Leaves the project (without saving) and returns to the main menu */
	public void close() {
		state.getWindow().setWindowCloseComponent(null);
		state.getWindow().setMainComponent(MainMenu.INSTANCE);
	}

	public void openTextures() { state.getWindow().setMainComponent(new TextureCollectionEdit(set, this)); }
	public void openItems() { state.getWindow().setMainComponent(new ItemCollectionEdit(set, this)); }
	public void openRecipes() { state.getWindow().setMainComponent(new RecipePortal(set, this)); }
	public void openDrops() { state.getWindow().setMainComponent(new DropsMenu(set, this)); }
	public void openProjectiles() { state.getWindow().setMainComponent(new ProjectilePortal(set, this)); }
	public void openContainers() { state.getWindow().setMainComponent(new ContainerPortal(set, this)); }
	public void openBlocks() { state.getWindow().setMainComponent(new BlockCollectionEdit(set, this, false)); }
	public void openSounds() { state.getWindow().setMainComponent(new SoundTypeCollectionEdit(this, set)); }
	public void openWorldGeneration() { state.getWindow().setMainComponent(new WorldGenerationPortal(this, set)); }
	public void openCombinedResourcepacks() { state.getWindow().setMainComponent(new CombinedResourcepackCollectionEdit(this, set)); }
	public void openExport() { state.getWindow().setMainComponent(new ExportMenu(set, this, fileName)); }

	// Direct entries to the collections that used to hide behind portal screens
	public void openCraftingRecipes() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.recipe.RecipeCollectionEdit(set, this)); }
	public void openCookingRecipes() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.recipe.cooking.CookingRecipeCollectionEdit(this, set)); }
	public void openSmithingRecipes() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.recipe.smithing.SmithingRecipeCollectionEdit(this, set)); }
	public void openUpgrades() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.upgrade.UpgradeCollectionEdit(this, set)); }
	public void openBlockDrops() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.drops.block.BlockDropCollectionEdit(set, this)); }
	public void openMobDrops() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.drops.mob.MobDropCollectionEdit(set, this)); }
	public void openProjectileCovers() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.projectile.cover.ProjectileCoverCollectionEdit(set, this)); }
	public void openProjectileList() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.projectile.ProjectileCollectionEdit(set, this)); }
	public void openEnergyTypes() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.container.energy.EnergyTypeCollectionEdit(this, set)); }
	public void openFuelRegistries() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.container.fuel.FuelRegistryCollectionEdit(this, set)); }
	public void openContainerList() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.container.ContainerCollectionEdit(set, this)); }
	public void openOreVeins() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.worldgen.OreVeinGeneratorCollectionEdit(this, set)); }
	public void openTrees() { state.getWindow().setMainComponent(new nl.knokko.customitems.editor.menu.edit.worldgen.TreeGeneratorCollectionEdit(this, set)); }

	/** Generates the wiki and shows the follow-up screen. Returns null on success, or an error message. */
	public String generateWiki() {
		try {
			new WikiGenerator(set, fileName).generate(new File(EditorFileManager.FOLDER + "/wiki/" + fileName));
			state.getWindow().setMainComponent(new AfterWikiMenu(fileName, this));
			return null;
		} catch (IOException ioTrouble) {
			return "Failed to create wiki: " + ioTrouble.getMessage();
		}
	}

	@Override
	protected void addComponents() {
		addComponent(this.errorComponent, 0.255F, 0.9F, 0.995F, 1.0F);
		addComponent(new DynamicTextButton("Quit", QUIT_BASE, QUIT_HOVER, this::close), 0.05F, 0.88F, 0.25F, 0.98F);
		addComponent(new DynamicTextButton("Save", SAVE_BASE, SAVE_HOVER, () -> {
			String error = save();
			if (error == null) setInfo("Saved successfully"); else setError(error);
		}), 0.1F, 0.7F, 0.25F, 0.8F);
		addComponent(new DynamicTextButton("Save and quit", SAVE_BASE, SAVE_HOVER, () -> {
			String error = save();
			if (error == null) close(); else setError(error);
		}), 0.1F, 0.59F, 0.35F, 0.69F);
		addComponent(new DynamicTextButton("Export...", SAVE_BASE, SAVE_HOVER, this::openExport), 0.1f, 0.48f, 0.3f, 0.58f);

		addComponent(new DynamicTextButton("Generate wiki", BUTTON, HOVER, () -> {
			String error = generateWiki();
			if (error != null) errorComponent.setText(error);
		}), 0.025f, 0.05f, 0.2f, 0.13f);

		addComponent(new DynamicTextButton("Textures", BUTTON, HOVER, this::openTextures), 0.6F, 0.825F, 0.8F, 0.9F);
		addComponent(new DynamicTextButton("Items", BUTTON, HOVER, this::openItems), 0.6F, 0.735F, 0.8F, 0.81F);
		addComponent(new DynamicTextButton("Recipes", BUTTON, HOVER, this::openRecipes), 0.6F, 0.645F, 0.8F, 0.72F);
		addComponent(new DynamicTextButton("Drops", BUTTON, HOVER, this::openDrops), 0.6F, 0.555F, 0.8F, 0.63F);
		addComponent(new DynamicTextButton("Projectiles", BUTTON, HOVER, this::openProjectiles), 0.6F, 0.465F, 0.875F, 0.54F);
		addComponent(new DynamicTextButton("Containers", BUTTON, HOVER, this::openContainers), 0.6f, 0.375f, 0.875f, 0.45f);
		addComponent(new DynamicTextButton("Blocks (1.13+)", BUTTON, HOVER, this::openBlocks), 0.6f, 0.285f, 0.875f, 0.36f);
		addComponent(new DynamicTextButton("Sounds", BUTTON, HOVER, this::openSounds), 0.6f, 0.195f, 0.8f, 0.27f);
		addComponent(new DynamicTextButton("World generation", BUTTON, HOVER, this::openWorldGeneration), 0.6f, 0.105f, 0.9f, 0.18f);
		addComponent(new DynamicTextButton("Combined resourcepacks", BUTTON, HOVER, this::openCombinedResourcepacks), 0.6f, 0.015f, 0.95f, 0.09f);

		HelpButtons.addHelpLink(this, "edit menu/index.html");
	}
}
