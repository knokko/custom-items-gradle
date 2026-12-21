package nl.knokko.customitems.editor.ui;

/**
 * What the form knows about the settings of the item editor: which ones are essential, which ones every item has,
 * and a short explanation for the most important ones. Keys are the lower-case labels of the old screens, without
 * the trailing colon. Adding an explanation for another setting only takes a new entry in {@link #HELP}.
 */
final class FormHints {

	private FormHints() {}

/** The few fields that are enough to create an item; everything else is tucked away as advanced */
static final java.util.Set<String> ESSENTIAL = java.util.Set.of("name", "display name", "internal item type", "texture");

/**
 * Settings that every item (or every tool) has. A setting that is not listed here belongs to the specific kind of
 * item that is edited (the block of a block item, the projectile of a gun...), so it is shown among the basics.
 */
static final java.util.Set<String> COMMON = java.util.Set.of(
		"alias", "lore", "attribute modifiers", "default enchantments", "item flags", "model", "on-hit player effects",
		"on-hit target effects", "commands", "replace on right click", "held/equipped potion effects",
		"nbt [1.12 to 1.20]", "attack range multiplier", "update automatically", "keep on death", "multi block break",
		"special melee damage source [1.12 to 1.18]", "attack effects", "wiki visibility", "custom melee damage source",
		"custom shoot damage source", "furnace burn time", "requires 2 hands", "is indestructible while dropped",
		"allow enchanting", "allow anvil actions", "max uses", "repair item", "durability loss on attack",
		"durability loss on block break", "ammo system", "requires permission");

static final java.util.Map<String, String> HELP = java.util.Map.ofEntries(
		java.util.Map.entry("name", "Internal name, unique in this item set. Used in commands, so avoid spaces."),
		java.util.Map.entry("display name", "The name players see in game. Supports color codes like &a."),
		java.util.Map.entry("internal item type", "The vanilla item this one is based on. It decides the basic behavior."),
		java.util.Map.entry("texture", "The image shown for this item. Load textures in the Textures category."),
		java.util.Map.entry("block", "The custom block that this item places when used."),
		java.util.Map.entry("projectile", "The projectile that is launched when the item is used."),
		java.util.Map.entry("alias", "Optional second name that can be used in commands."),
		java.util.Map.entry("max uses", "How many times the item can be used before it breaks. -1 makes it unbreakable."),
		java.util.Map.entry("repair item", "The item that repairs this one in an anvil."),
		java.util.Map.entry("update automatically", "Replaces old copies in inventories when you change this item."),
		java.util.Map.entry("keep on death", "The owner keeps the item when they die."),
		java.util.Map.entry("requires 2 hands", "Cannot be used while the other hand holds something."),
		java.util.Map.entry("wiki visibility", "Whether the item appears in the generated wiki."),
		java.util.Map.entry("furnace burn time", "Ticks this item burns as fuel in a furnace. 0 means it is no fuel."),
		java.util.Map.entry("attack range multiplier", "Scales how far the item can hit. 1 is the normal range.")
);
}
