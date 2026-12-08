# Kiosk UI Redesign Specification

Document ID: KIOSK_REDESIGN
Revision: 1
Status: Approved
Created: 2026-12-06T12:42:00+08:00
Updated: 2026-12-06T12:42:00+08:00
Approval Reference: Len approved the kiosk layout redesign, chosen component directions, four-step Family Meal Deal flow, JAR rebuild, and branch push on 2026-12-06 (`docs/design/mockups/GEMINI_PROMPT.md`, 2026-12-06T12:40:00+08:00).

## Purpose and scope

This specification records the approved layout, visual hierarchy, and custom component directions for the five redesigned Jollibye customer kiosk screens.
No new features, pricing changes, data-structure changes, algorithm changes, or staff screen changes are authorized by this document.
All existing behavior, validation rules, navigation targets, and service calls remain intact unless explicitly modified below.

## Authoritative design sources

- Screen mockups at 1920x1080 and 1366x768: `docs/design/mockups/home-*.png`, `menu-*.png`, `map-*.png`, `map-selected-*.png`, `combo-*.png`, and `family-*.png`.
- Shared tokens, sizes, colors, and spacing: `docs/design/mockups/source/mock.css` and the HTML screen sources in `docs/design/mockups/source/`.
- Component direction studies: `docs/design/mockups/row-and-epitaph-variants.png` and `docs/design/mockups/source/variants.html`.
- Chosen plot row strip component: Direction B, Kitchen order rail, replacing the placeholder pills in `family-*.png`.
- Chosen epitaph ideas component: Direction A, Wreath ribbons, replacing the placeholder chips in `combo-*.png`.
- JavaFX renders match the mockups in layout, proportions, spacing, and hierarchy rather than pixel-for-pixel browser font rendering.

## New image assets

All images reside in `src/main/resources/jollibye/images/` and are exposed as constants in `jollibye.ui.common.Images`.

- Order rail assets: `order-rail.png` (1600x80, transparent) and `order-ticket-blank.png` (240x320, transparent).
- Wreath ribbon assets: `ribbon-sash-white.png` and `ribbon-sash-red.png` (2172x724, transparent), cropped via an `ImageView` viewport around the sash body band (roughly y 235 to y 495 in native coordinates) with text kept inside the gold trim.
- Unused companion assets (`plot-open-topdown.png`, `plot-taken-topdown.png`, `plot-reserved-topdown.png`, `sympathy-card-blank.png`) remain in `src/main/resources/jollibye/images/` and are not wired into the UI.
- Large PNG assets are loaded at display resolution using `new Image(url, width, height, true, true)` to keep memory low.
- Missing images continue to degrade gracefully without errors or crashes.

## Screen and shared UI changes

### 1. Shared controls and stylesheet (`jollibye.css` and `UiControls`)

- Kiosk Back and Home buttons, filter chips, plot-count chips, epitaph idea options, and plot map cells are at least 64px tall; staff control sizes remain unchanged.
- The kiosk header is 96px tall with the logo, screen title, outlined Back button, and honey Home button.
- The stepper bar renders flat numbered circles joined by horizontal connector lines: completed steps show a green circle with an `SVGPath` check, the current step shows a red circle with bold ink text, and future steps show outlined cream circles with muted text.
- Primary buttons define an explicit disabled style with a sand/cancelled fill, muted text, dashed border, and no shadow.
- Every forward and back button uses one consistent arrow drawn as an `SVGPath`, and all ASCII `<-` arrows are removed.

### 2. S02 Home (`HomeScreen`)

- The hero banner fills roughly 60 percent of the main content height with the park photo, dark gradient scrim, headline (`A service to die for.`), subtitle, XL red `Start My Order` button with forward arrow, meta summary line, and waving Bye-Bee.
- Below the hero sit three tiles in one row: Family Meal Deal with photo and honey `Build Family Deal` button, `Sold out?` with `Join Queue` and sorry Bye-Bee, and `About Jollibye` with `Read About` and celebrating Bye-Bee.
- The `NOW SERVING` badge and the header Back button are removed; the `Staff Login` link remains in the bottom-right corner.

### 3. S03 Plot Menu (`PlotMenuScreen`)

- All five neighborhoods appear in one horizontal row at both 1920x1080 and 1366x768 (and cleanly at 1280x720) without page scrolling.
- Each card photo grows to fill available card height, with the feature badge at top-left, open count (or `Sold out`) at bottom-left, and section code at bottom-right.
- The `Starts at` caption appears above the red price.
- The Family Meal Deal shortcut moves out of the filter chips into a separate honey-tinted tile on the right side of the filter row.
- At 1366x768 and smaller heights (viewport height 800px or less), descriptions and bullet points hide so all five cards fit cleanly without scrolling.

### 4. S04 Plot Map (`PlotMapScreen`)

- The 10x6 plot grid stretches to fill its card horizontally and vertically.
- Reserved cells display a soft honey fill with a dashed honey border.
- The selected cell displays a red fill surrounded by a white and red ring.
- The side panel displays `No plot selected yet` with the disabled `Pick a plot first` button before a selection, and displays `Plot <ID> selected` with the enabled `Build Your Combo` button after a selection.

### 5. S05 Build Combo (`ComboBuilderPane`, `CustomizeOrderScreen`, `HeadstonePreview`, `PricePanel`)

- The Build Combo step fits in three columns without page scrolling: headstone cards, live preview, epitaph box, and wreath ribbons on the left; five tappable add-on rows with photo, name, price, and custom checkbox in the middle; the Order Tray, primary Next button, and `Clear Fields` button on the right.
- Order Tray line-item prices align cleanly in a right-aligned column.
- Epitaph idea options render as wreath ribbons below the preview and epitaph field, switching the picked ribbon to `ribbon-sash-red.png` with white text.

### 6. S07 Family Meal Deal (`FamilyDealScreen`, `OrderRailStrip`, `OrderConfirmScreen`)

- The Family Meal Deal flow splits into four steps: `Pick Plots`, `Build Combo`, `Family Details`, and `Review`.
- Step 1 (`Pick Plots`) contains the section selector, plot-count chips (`2 plots` to `6 plots`, with `10% off for 3 or more` beside the label), the `Available Adjacent Plots (Row LinkedList)` selector with its verbatim `Found by walking each row's LinkedList in physical order.` help line, and the Kitchen order rail strip.
- Step 2 (`Build Combo`) reuses the S05 three-column combo layout.
- Step 3 (`Family Details`) presents the family contact and occupant form, and Step 4 (`Review`) shows `OrderConfirmScreen` with the four-step Family Deal stepper.

### 7. Kitchen Order Rail Strip (`OrderRailStrip`)

- Displays one hanging ticket per plot in the selected row from head to tail, built directly by walking that row's existing `LinkedList<Plot>` without introducing a new data structure.
- Tickets hang from `order-rail.png` with `HEAD` and `TAIL` tags at the rail ends.
- Each ticket uses `order-ticket-blank.png` and displays `ROW n`, the two-digit plot number, and a rotated rubber-stamp label: `TAKEN` (occupied), `ON HOLD` (reserved), `OPEN` (available), or `YOURS` (selected, hanging lower with a red top edge).

## Verification plan

- After each implementation phase, run `.\scripts\check.ps1` and `.\scripts\responsive-test.ps1` across 1280x720, 1366x768, and 1920x1080.
- Capture responsive preview snapshots and inspect every redesigned screen by eye against `docs/design/mockups/`, attaching snapshots and results under `docs/evidence/`.
- Preserve `backend/jollibye_data.sql` uncommitted state and never stage or commit it.
- Rebuild `out\jollibye.jar` via `.\scripts\package.ps1` and verify launch from a temporary copy folder before pushing `claude/project-thread-8ijody`.
