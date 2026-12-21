package nl.knokko.customitems.editor.ui;

import nl.knokko.customitems.editor.menu.edit.EditMenu;
import nl.knokko.customitems.itemset.ItemSet;

import java.util.List;
import java.util.function.IntSupplier;

/** The content categories of an open project, shared by the sidebar and the overview. */
public final class Workspace {

	private Workspace() {}

	public record Category(Icon icon, String label, String blurb, IntSupplier count, Runnable open) {

		public String summary() {
			int n = count.getAsInt();
			return n + (n == 1 ? " entry" : " entries") + " - " + blurb;
		}
	}

	public static List<Category> categories(EditMenu m) {
		ItemSet s = m.getSet();
		return List.of(
				new Category(Icon.TEXTURE, "Textures", "images used by items", s.textures::size, m::openTextures),
				new Category(Icon.ITEM, "Items", "tools, weapons, armor", s.items::size, m::openItems),
				new Category(Icon.BLOCK, "Blocks", "custom blocks (1.13+)", s.blocks::size, m::openBlocks),
				new Category(Icon.RECIPE, "Recipes", "crafting, cooking, smithing",
						() -> s.craftingRecipes.size() + s.cookingRecipes.size() + s.smithingRecipes.size(), m::openRecipes),
				new Category(Icon.DROP, "Drops", "block and mob drops",
						() -> s.blockDrops.size() + s.mobDrops.size(), m::openDrops),
				new Category(Icon.PROJECTILE, "Projectiles", "custom projectiles", s.projectiles::size, m::openProjectiles),
				new Category(Icon.CONTAINER, "Containers", "custom inventories", s.containers::size, m::openContainers),
				new Category(Icon.SOUND, "Sounds", "custom sound types", s.soundTypes::size, m::openSounds),
				new Category(Icon.WORLD, "World generation", "ores and trees",
						() -> s.oreGenerators.size() + s.treeGenerators.size(), m::openWorldGeneration),
				new Category(Icon.PACK, "Resourcepacks", "combined resourcepacks", s.combinedResourcepacks::size, m::openCombinedResourcepacks)
		);
	}
}
