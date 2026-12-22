# Editor UI architecture

The Editor window is a Swing application (FlatLaf dark theme). Everything lives in
`editor/src/main/java/nl/knokko/customitems/editor/ui`. The old `gui` library is still used by the
screens that have not been rewritten, see "Legacy screens" below.

## Map of the package

| Area | Classes | Role |
|------|---------|------|
| Design system | `Theme`, `Icon`, `PixelArt`, `Hover` | Colors, fonts, spacing tokens; vector icons; original pixel-art sprites; one shared timer for all hover animations |
| Base components | `KButton`, `Card`, `NavButton`, `EntryCard`, `Toast`, `FadePanel`, `WrapLayout`, `ResponsiveGrid` | Small, flat components. Layouts adapt to the window width (no fixed positions) |
| Shell | `EditorShell`, `Sidebar`, `StatusBar`, `CommandPalette` | The window: sidebar, content area, status bar, Ctrl K palette (also used as an in-place chooser) |
| Native screens | `HomeView`, `LoadView`, `CreateView`, `WorkspaceView`, `CollectionView`, `Workspace` | Screens written for this UI |
| Legacy bridge | `LegacyWindow`, `LegacyForm`, `FormWidgets`, `FormHints`, `FormSection`, `FormTabs`, `FormRows`, `ItemPreview` | Shows old screens as native forms (see below) |

## Navigation
`EditorShell.onLegacyScreen` is the single place that decides how a screen is shown. Whenever old code calls
`window.setMainComponent(screen)`, the shell picks, in this order: the native home/load/create screens, the project
overview (`EditMenu`), a chooser overlay (`Picker`), a collection grid (`DedicatedCollectionEdit`), a generated form
(`LegacyForm`), and finally the old renderer as a fallback (a message is printed to stderr).

## Legacy screens
The 100+ edit screens extend `GuiMenu` and place components at fractional coordinates. `LegacyForm` reads those
components and builds a Swing form from them; user actions are forwarded to the original components, so validation and
navigation logic is unchanged. A screen is converted only when all its components are of a known kind
(`LegacyForm.supports`); otherwise the old renderer is used.

How a form is built (`LegacyForm.rebuild`):
1. Components are grouped into horizontal segments (rows, split into columns), in reading order.
2. A label alone on its line followed by buttons is a section title; a label followed by a control is a setting.
3. Settings become rows (name + control), toggles become check boxes, "Change..." buttons become tiles.
4. Item editors (`FormHints.ESSENTIAL` found) show the essentials first with a live `ItemPreview`; everything else is
   behind "Show advanced settings", organised in tabs (`FormTabs`).

5. Two layouts keep their geometry instead of being flattened: a nested menu of buttons in a grid (the crafting grid
   of a recipe, `LegacyForm.buttonGrid`) and a nested menu of `SlotCell`s (container slots and recipe slots,
   `SlotGrid`). A component of a custom kind joins a form by implementing a small interface like `SlotCell`.
6. Explanatory leftovers of the old layout ("Note:", "You can scroll down for more") are dropped.

To explain another setting in the UI, add an entry to `FormHints.HELP`. To make a screen with a new kind of component
convertible, handle that component in `FormWidgets.createWidget` and `LegacyForm.supports`.

## Rewriting a screen natively
Prefer a dedicated native view over adding special cases to `LegacyForm`: create a view extending `FormPage`, expose the
needed actions as public methods on the old menu class (like `EditMenu`, `LoadMenu` do), and route to it in
`EditorShell.onLegacyScreen`.

## Testing and screenshots
`-Dkci.window=800x600` forces a window size. Screens can be captured headlessly with Xvfb (see the PR description).
`UiGallery` shows all base components on one page.
