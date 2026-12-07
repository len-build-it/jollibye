# Prompt for Gemini: build the kiosk UI redesign

Created: 2026-12-06T12:40:00+08:00

Paste everything below the line into Gemini, run from the project root `C:\Users\User\Desktop\cc104-final`.

---

You are the implementing agent for the Jollibye JavaFX kiosk in this repository.
Follow `AGENTS.md`, `GEMINI.md`, `docs/SPEC_INDEX.md`, and the current root `HANDOFF.md` before you write code, including the phase, check, evidence, commit, and three-attempt recovery rules.

## What Len approved

On 2026-12-06 Len approved the kiosk layout redesign shown in `docs/design/mockups/` and asked for it to be built, the JAR rebuilt, and the work committed and pushed to GitHub.
That approval covers the five redesigned customer screens, the chosen plot row strip and epitaph idea components named below, and splitting the Family Meal Deal flow into four steps.
Record this approval in a new design document `docs/design/KIOSK_REDESIGN.md` (revision 1, Approved, Philippine-time timestamps), add it to `docs/SPEC_INDEX.md`, and point `HANDOFF.md` at it before you start coding.
Do not add features, change pricing, change data structures or algorithms, or change staff screens.

## Design sources

- Approved screen mockups at 1920x1080 and 1366x768: `docs/design/mockups/home-*.png`, `menu-*.png`, `map-*.png` (no plot selected), `map-selected-*.png`, `combo-*.png`, `family-*.png`.
- Exact sizes, colors, and spacing: the HTML and CSS in `docs/design/mockups/source/`; `mock.css` holds the shared tokens and controls.
- Component directions: `docs/design/mockups/row-and-epitaph-variants.png` and `source/variants.html`.
- Chosen components: plot row strip direction **B, Kitchen order rail**, and epitaph ideas direction **A, Wreath ribbons**.
- The full-screen mockups were drawn before those components were chosen, so the row strip in `family-*.png` and the idea chips in `combo-*.png` must use the chosen components instead of the pills shown there.
- The mockups are web renders; match their layout, sizes, and hierarchy in JavaFX, not pixel-for-pixel font rendering.

## Images to use

All images are in `src/main/resources/jollibye/images/`; add constants for the new ones in `jollibye.ui.common.Images` next to the existing ones.

- Existing: `logo.png`, `byebee-*.png`, `hero-single-plot.png`, `hero-family-deal.png`, `section-*.png`, `headstone-*.png`, `addon-*.png`.
- New for the order rail: `order-rail.png` (1600x80, transparent) and `order-ticket-blank.png` (240x320, transparent).
- New for the wreath ribbons: `ribbon-sash-white.png` and `ribbon-sash-red.png` (2172x724, transparent); the sash body sits roughly between y 235 and y 495, so set a viewport on that band and keep the ribbon text inside the gold trim.
- Also present but not used by the chosen directions: `plot-open-topdown.png`, `plot-taken-topdown.png`, `plot-reserved-topdown.png`, `sympathy-card-blank.png`; leave them in place and do not wire them in.
- Several new PNGs are 1 to 4 MB; load them with `new Image(url, width, height, true, true)` at display size so memory stays low.
- Keep the existing fallback behavior: if an image is missing, the screen must still render without errors.

## Changes by screen

Keep every existing behavior, validation, navigation target, and data call; only layout and styling change unless a line below says otherwise.

1. Shared, `jollibye.css` and `UiControls`:
   - Kiosk Back and Home buttons, filter chips, plot-count chips, epitaph idea options, and plot map cells are at least 64px tall; staff sizes stay as they are.
   - Header is 96px with the logo, title, Back (outlined), and Home (honey).
   - The stepper becomes flat numbered circles joined by lines: done steps are green with a check drawn as an SVGPath, the current step is red, future steps are outlined; it is not a set of pill buttons.
   - Add an explicit disabled style for the primary button: sand fill, muted text, dashed border, no shadow.
   - Use one arrow style, drawn as an SVGPath, on every forward and back button; remove the ASCII `<-` arrows.
2. S02 Home: hero banner fills about 60 percent of the height with the headline, line, Start My Order button, and Bye-Bee; below it three tiles in one row (Family Meal Deal with photo, Sold out? Join Queue, About Jollibye); remove the "NOW SERVING" label and the header Back button; keep the Staff Login link bottom right.
3. S03 Plot Menu: all five neighborhoods in one row at both sizes; photos grow to fill the card height; feature badge top-left on the photo, open count bottom-left, section code bottom-right; "Starts at" above the price; Family Meal Deal moves out of the filter chips into a separate honey tile on the right of the filter row; at 1366x768 hide the description and bullets so the cards fit without scrolling.
4. S04 Plot Map: the 10x6 grid stretches to fill its card; reserved cells use a dashed honey border; the selected cell gets a red fill with a white and red ring; the side panel shows "No plot selected yet" with the disabled "Pick a plot first" button, and after a selection shows "Plot GRDN-R4-06 selected" style text with the enabled Build Your Combo button.
5. S05 Build Combo: three columns that fit without page scrolling: headstone cards, live preview, and epitaph on the left; the five add-ons as tappable rows with photo, name, price, and a checkbox in the middle; the order tray, Next, and Clear Fields on the right; order tray prices sit in a right-aligned column; the epitaph ideas use the wreath ribbons below the preview and epitaph field, with the picked ribbon switching to `ribbon-sash-red.png` and white text.
6. S07 Family Meal Deal: four steps, Pick Plots, Build Combo, Family Details, Review; the new Pick Plots step holds section, plot count chips (2 to 6 plots, with "10% off for 3 or more" beside the label), the "Available Adjacent Plots (Row LinkedList)" selector and its "Found by walking each row's LinkedList in physical order." help line, both kept word for word, and the order rail strip; the Build Combo step reuses the S05 combo layout.
7. Order rail strip: one ticket per plot in the chosen row from head to tail, hung from `order-rail.png` with HEAD and TAIL tags at the rail ends; each ticket shows ROW n, the two-digit plot number, and a rotated rubber-stamp label: TAKEN (occupied), ON HOLD (reserved), OPEN (available), YOURS (selected, hangs lower with a red top edge); build it from the row's existing LinkedList walk, not a new data structure.

## Checks, evidence, and commits

- After each phase run `.\scripts\check.ps1` and `.\scripts\responsive-test.ps1`; both must pass at 1280x720, 1366x768, and 1920x1080.
- Compare the screens against the mockups by eye using the responsive preview snapshots, and attach those snapshots to `docs/evidence/` with the actual commands, results, and timestamps.
- `backend/jollibye_data.sql` already has uncommitted changes and launching the app rewrites it; never stage or commit it, and run `.\scripts\smoke.ps1` only if you restore that file to its pre-run content afterwards.
- Stage only the paths each phase changed, including the eight new images and `docs/design/mockups/`; never use blanket staging; never stage the untracked `.agents/skills/impeccable/`, `.claude/`, or `.codex/` folders.
- Use conventional commit messages, one per phase, with no agent co-author line.

## Finish

1. Run `.\scripts\package.ps1` to rebuild `out\jollibye.jar`, then confirm the JAR starts with `java -jar out\jollibye.jar` from a temporary copy of the folder so the real `data\` and `backend\` files are not rewritten.
2. Note that `out/` is git-ignored, so the JAR is rebuilt locally and is not pushed.
3. Update `HANDOFF.md` with completed work, checks run, anything left, and the next action, and commit it.
4. Push the current branch with `git push -u origin claude/project-thread-8ijody`; do not push to `main`, force-push, or open a pull request unless Len asks.
5. Report the commit hashes, check results, and any screen that still differs from its mockup.
