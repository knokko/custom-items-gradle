package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.EditMenu;
import nl.knokko.customitems.itemset.ItemSet;

import java.util.List;
import java.util.function.IntSupplier;

/** The content categories of an open project, shared by the sidebar and the overview. Every entry opens a list directly. */
public final class Workspace {

	private Workspace() {}

	public record Category(String group, Icon icon, String label, String blurb, IntSupplier count, Runnable open) {

		public String summary() {
			int n = count.getAsInt();
			return n + (n == 1 ? " entry" : " entries") + " - " + blurb;
		}
	}

	public static List<Category> categories(EditMenu m) {
		ItemSet s = m.getSet();
		return List.of(
				new Category("Content", Icon.ITEM, "Items", "tools, weapons, armor", s.items::size, m::openItems),
				new Category("Content", Icon.TEXTURE, "Textures", "images used by items", s.textures::size, m::openTextures),
				new Category("Content", Icon.BLOCK, "Blocks", "custom blocks (1.13+)", s.blocks::size, m::openBlocks),
				new Category("Crafting", Icon.RECIPE, "Crafting recipes", "shaped and shapeless", s.craftingRecipes::size, m::openCraftingRecipes),
				new Category("Crafting", Icon.RECIPE, "Cooking recipes", "furnaces (1.13+)", s.cookingRecipes::size, m::openCookingRecipes),
				new Category("Crafting", Icon.RECIPE, "Smithing recipes", "smithing table (1.20+)", s.smithingRecipes::size, m::openSmithingRecipes),
				new Category("Crafting", Icon.MERGE, "Upgrades", "item upgrades", s.upgrades::size, m::openUpgrades),
				new Category("World", Icon.DROP, "Block drops", "what blocks drop", s.blockDrops::size, m::openBlockDrops),
				new Category("World", Icon.DROP, "Mob drops", "what mobs drop", s.mobDrops::size, m::openMobDrops),
				new Category("World", Icon.WORLD, "Ore veins", "generated ores", s.oreGenerators::size, m::openOreVeins),
				new Category("World", Icon.WORLD, "Trees", "generated trees", s.treeGenerators::size, m::openTrees),
				new Category("Gameplay", Icon.PROJECTILE, "Projectiles", "custom projectiles", s.projectiles::size, m::openProjectileList),
				new Category("Gameplay", Icon.PROJECTILE, "Projectile covers", "how projectiles look", s.projectileCovers::size, m::openProjectileCovers),
				new Category("Gameplay", Icon.CONTAINER, "Containers", "custom inventories", s.containers::size, m::openContainerList),
				new Category("Gameplay", Icon.CONTAINER, "Energy types", "for containers", s.energyTypes::size, m::openEnergyTypes),
				new Category("Gameplay", Icon.CONTAINER, "Fuel registries", "for containers", s.fuelRegistries::size, m::openFuelRegistries),
				new Category("Gameplay", Icon.SOUND, "Sounds", "custom sound types", s.soundTypes::size, m::openSounds),
				new Category("Packaging", Icon.PACK, "Resourcepacks", "combined resourcepacks", s.combinedResourcepacks::size, m::openCombinedResourcepacks)
		);
	}
}
