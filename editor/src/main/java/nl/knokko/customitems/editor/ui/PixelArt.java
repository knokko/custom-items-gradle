package nl.knokko.customitems.editor.ui;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Small original 16x16 pixel-art sprites (in the spirit of the game's item icons) drawn in code, so the editor can
 * show playful icons without shipping any asset of the game. Sprites are cached and meant to be scaled with
 * nearest-neighbour interpolation.
 */
public final class PixelArt {

	private PixelArt() {}

	private static final int OUTLINE = 0xFF15171C;
	private static final int STEEL = 0xFFCDD5DD, STEEL_DARK = 0xFF8D99A6, WOOD = 0xFF9A6A35, WOOD_DARK = 0xFF63401F;
	private static final int GOLD = 0xFFE0B040, LEATHER = 0xFF8A5532, CREAM = 0xFFEFE6CC;
	private static final int GRASS = 0xFF64A835, DIRT = 0xFF8C5E3C, DIRT_DARK = 0xFF6D4528, CYAN = 0xFF4FDCDC, CYAN_DARK = 0xFF1E9AA0;

	private static final Map<String, BufferedImage> CACHE = new HashMap<>();

	/** The sprite that fits the given label (like "Pickaxe" or "Blocks"), or null when there is none */
	public static BufferedImage forLabel(String label) {
		String l = label.toLowerCase(Locale.ROOT);
		String[][] keys = {
				{"drop", "bag"}, {"sword", "sword"}, {"pickaxe", "pickaxe"}, {"axe", "axe"}, {"shovel", "shovel"}, {"hoe", "hoe"},
				{"bow", "bow"}, {"arrow", "arrow"}, {"projectile", "arrow"}, {"helmet", "helmet"}, {"chestplate", "chestplate"},
				{"leggings", "leggings"}, {"boots", "boots"}, {"shield", "shield"}, {"wand", "wand"}, {"block", "block"},
				{"world", "block"}, {"container", "chest"}, {"chest", "chest"}, {"recipe", "book"}, {"upgrade", "gem"}, {"ore", "block"}, {"tree", "block"}, {"energy", "gem"}, {"fuel", "bag"}, {"cover", "arrow"}, {"pack", "book"},
				{"texture", "frame"}, {"sound", "note"}, {"drop", "bag"}, {"item", "gem"}, {"simple", "gem"}, {"gun", "gun"}, {"elytra", "wings"}, {"food", "potion"}, {"potion", "potion"}, {"disc", "disc"},
				{"shear", "shears"}, {"throwable", "ball"}, {"trident", "trident"}
		};
		for (String[] k : keys) if (l.contains(k[0])) return get(k[1]);
		return null;
	}

	public static synchronized BufferedImage get(String name) {
		return CACHE.computeIfAbsent(name, PixelArt::draw);
	}

	private static BufferedImage draw(String name) {
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		switch (name) {
			case "sword" -> { line(img, 13, 2, 6, 9, STEEL); line(img, 14, 3, 7, 10, STEEL_DARK); line(img, 3, 8, 8, 13, GOLD);
				line(img, 5, 11, 2, 14, WOOD); }
			case "pickaxe" -> { line(img, 3, 14, 11, 6, WOOD); poly(img, STEEL, 5, 6, 7, 3, 11, 2, 14, 5, 14, 7, 11, 5, 8, 5);
				line(img, 6, 5, 12, 3, STEEL_DARK); }
			case "axe" -> { line(img, 3, 14, 11, 6, WOOD); poly(img, STEEL, 8, 2, 13, 2, 14, 7, 9, 8, 10, 5); }
			case "shovel" -> { line(img, 3, 14, 10, 7, WOOD); poly(img, STEEL, 10, 2, 14, 2, 14, 6, 10, 10, 9, 5); }
			case "hoe" -> { line(img, 3, 14, 11, 6, WOOD); poly(img, STEEL, 7, 2, 14, 2, 14, 4, 9, 4, 9, 7, 7, 7); }
			case "bow" -> { line(img, 10, 1, 7, 2, WOOD); line(img, 7, 2, 4, 6, WOOD); line(img, 4, 6, 4, 10, WOOD);
				line(img, 4, 10, 7, 14, WOOD); line(img, 7, 14, 10, 15, WOOD); line(img, 10, 1, 10, 15, CREAM); }
			case "arrow" -> { line(img, 2, 13, 12, 3, WOOD); poly(img, STEEL, 10, 1, 15, 1, 15, 6, 13, 4); line(img, 2, 13, 2, 10, CREAM);
				line(img, 2, 13, 5, 13, CREAM); }
			case "helmet" -> { poly(img, STEEL, 4, 3, 11, 3, 13, 6, 13, 11, 10, 11, 10, 8, 5, 8, 5, 11, 2, 11, 2, 6); }
			case "chestplate" -> { poly(img, STEEL, 1, 3, 5, 2, 7, 4, 8, 4, 10, 2, 14, 3, 14, 8, 11, 8, 11, 14, 4, 14, 4, 8, 1, 8); }
			case "leggings" -> { poly(img, STEEL, 3, 2, 12, 2, 13, 6, 13, 14, 9, 14, 8, 7, 7, 14, 3, 14, 2, 6); }
			case "boots" -> { poly(img, LEATHER, 1, 4, 6, 4, 6, 10, 7, 13, 1, 13); poly(img, LEATHER, 9, 4, 14, 4, 14, 13, 8, 13, 9, 10); }
			case "shield" -> { poly(img, WOOD, 2, 2, 13, 2, 13, 9, 11, 12, 8, 14, 5, 12, 2, 9); poly(img, STEEL, 6, 5, 9, 5, 9, 9, 6, 9); }
			case "wand" -> { line(img, 3, 14, 10, 7, WOOD); line(img, 12, 2, 12, 6, GOLD); line(img, 10, 4, 14, 4, GOLD); }
			case "block" -> { poly(img, GRASS, 8, 1, 14, 4, 8, 7, 2, 4); poly(img, DIRT, 2, 5, 8, 8, 8, 14, 2, 11); poly(img, DIRT_DARK, 9, 8, 14, 5, 14, 11, 9, 14); }
			case "chest" -> { poly(img, WOOD, 2, 4, 13, 4, 13, 13, 2, 13); line(img, 2, 8, 13, 8, WOOD_DARK); poly(img, GOLD, 7, 7, 8, 7, 8, 10, 7, 10); }
			case "book" -> { poly(img, LEATHER, 2, 2, 13, 2, 13, 14, 2, 14); poly(img, CREAM, 4, 3, 12, 3, 12, 12, 4, 12); line(img, 3, 2, 3, 14, WOOD_DARK); }
			case "frame" -> { poly(img, WOOD, 1, 2, 14, 2, 14, 13, 1, 13); poly(img, 0xFF7FB5E8, 3, 4, 12, 4, 12, 11, 3, 11);
				poly(img, GRASS, 3, 9, 6, 6, 9, 9, 12, 7, 12, 11, 3, 11); }
			case "note" -> { poly(img, CYAN, 3, 9, 7, 9, 7, 13, 3, 13); line(img, 7, 3, 7, 11, CYAN_DARK); line(img, 7, 3, 12, 5, CYAN_DARK); }
			case "bag" -> { poly(img, LEATHER, 4, 5, 11, 5, 13, 10, 11, 14, 4, 14, 2, 10); line(img, 5, 3, 10, 3, WOOD_DARK); line(img, 5, 5, 10, 5, GOLD); }
			case "gun" -> { poly(img, STEEL_DARK, 2, 4, 14, 4, 14, 7, 7, 7, 6, 13, 3, 13, 4, 7, 2, 7); }
			case "potion" -> { poly(img, 0xFFB8C8D8, 6, 1, 10, 1, 10, 5, 6, 5); poly(img, 0xFFD04050, 4, 6, 11, 6, 13, 12, 12, 14, 3, 14, 2, 12);
				line(img, 4, 7, 4, 10, 0xFFF08A95); }
			case "disc" -> { poly(img, 0xFF3A3F4B, 5, 1, 10, 1, 14, 5, 14, 10, 10, 14, 5, 14, 1, 10, 1, 5); poly(img, GOLD, 6, 6, 9, 6, 9, 9, 6, 9); }
			case "shears" -> { line(img, 3, 3, 12, 12, STEEL); line(img, 12, 3, 3, 12, STEEL_DARK); poly(img, WOOD, 1, 12, 4, 12, 4, 15, 1, 15);
				poly(img, WOOD, 11, 12, 14, 12, 14, 15, 11, 15); }
			case "ball" -> { poly(img, 0xFFEFF4F8, 5, 2, 10, 2, 13, 5, 13, 10, 10, 13, 5, 13, 2, 10, 2, 5); line(img, 4, 9, 9, 4, 0xFFB8C8D8); }
			case "trident" -> { line(img, 8, 5, 8, 15, WOOD); line(img, 4, 2, 4, 6, CYAN); line(img, 12, 2, 12, 6, CYAN); line(img, 8, 1, 8, 5, CYAN);
				line(img, 4, 6, 12, 6, CYAN_DARK); }
			case "wings" -> { poly(img, 0xFF8E8AA8, 8, 2, 8, 14, 2, 10, 1, 5); poly(img, 0xFF8E8AA8, 8, 2, 8, 14, 14, 10, 15, 5); line(img, 8, 2, 8, 14, WOOD_DARK); }
			default -> { poly(img, CYAN, 4, 2, 11, 2, 14, 6, 8, 14, 2, 6); line(img, 2, 6, 14, 6, CYAN_DARK); line(img, 5, 2, 8, 6, CYAN_DARK); }
		}
		outline(img);
		return img;
	}

	private static void line(BufferedImage img, int x0, int y0, int x1, int y1, int color) {
		int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, err = dx + dy;
		while (true) {
			set(img, x0, y0, color);
			if (x0 == x1 && y0 == y1) break;
			int e2 = 2 * err;
			if (e2 >= dy) { err += dy; x0 += sx; }
			if (e2 <= dx) { err += dx; y0 += sy; }
		}
	}

	private static void poly(BufferedImage img, int color, int... xy) {
		Polygon p = new Polygon();
		for (int i = 0; i + 1 < xy.length; i += 2) p.addPoint(xy[i], xy[i + 1]);
		for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) if (p.contains(x + 0.5, y + 0.5)) set(img, x, y, color);
	}

	private static void set(BufferedImage img, int x, int y, int color) {
		if (x >= 0 && y >= 0 && x < 16 && y < 16) img.setRGB(x, y, color);
	}

	/** Dark border around everything that was drawn, which gives the icons their typical crisp look */
	private static void outline(BufferedImage img) {
		BufferedImage copy = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		copy.getGraphics().drawImage(img, 0, 0, null);
		for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
			if ((copy.getRGB(x, y) >>> 24) != 0) continue;
			boolean near = false;
			for (int dy = -1; dy <= 1 && !near; dy++) for (int dx = -1; dx <= 1; dx++) {
				int nx = x + dx, ny = y + dy;
				if (nx >= 0 && ny >= 0 && nx < 16 && ny < 16 && (copy.getRGB(nx, ny) >>> 24) != 0) { near = true; break; }
			}
			if (near) img.setRGB(x, y, OUTLINE);
		}
	}
}
