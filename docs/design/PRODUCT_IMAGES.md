# Product Image Generation Guide: Jollibye Kiosk

Created: 2026-11-25T13:32:00+08:00
Updated: 2026-11-25T13:32:00+08:00

## How to use this list

Save each generated PNG into `src/main/resources/jollibye/images/` using the exact filename below.
The kiosk automatically detects and displays each PNG at runtime.
Until a file is added, the app renders a built-in pure-Java illustrated preview so no screen ever shows a broken image.

## Shared style rules

- Keep all visuals warm, bright, sunny, cheerful, and classroom-appropriate.
- Avoid gore, blood, grim horror lighting, real people, watermarks, text overlays, and any real Jollibee logos or trademarks.
- Use consistent daylight lighting and clean framing so all cards look like a cohesive fast-food kiosk menu board for a peaceful memorial park.

## 1. Cemetery Sections (5 required images)

Recommended size: `640 x 400` px (16:10 landscape PNG).

| # | Section | Exact filename | Suggested AI prompt |
| --- | --- | --- | --- |
| 1 | Premium Hillside (`HILL`) | `section-hill.png` | Sunny panoramic hilltop memorial garden park in the Philippines, manicured emerald green tiered terraces overlooking soft rolling hills and golden clouds, neat white stone walkways, serene warm morning sunlight, clean architectural photography, no text, no people |
| 2 | Garden of Rest (`GRDN`) | `section-grdn.png` | Peaceful sunlit botanical memorial park lawn lined with blooming tropical flowers, soft lavender and warm yellow flower beds, trimmed hedges, paved garden path, bright inviting daytime photography, no text, no people |
| 3 | Sunrise Lawn (`SUNR`) | `section-sunr.png` | Golden hour sunrise over an open lush green memorial meadow, warm peach and honey sunlight streaming across manicured grass and gentle dew, tranquil upscale park atmosphere, crisp real-world photography, no text, no people |
| 4 | Family Terrace (`FAMT`) | `section-famt.png` | Spacious shaded family memorial garden terrace with wide manicured lawn plots, elegant stone seating pavilion and flowering shade trees, warm welcoming afternoon light, clean real-world architectural photo, no text, no people |
| 5 | Quiet Corner (`QUIE`) | `section-quie.png` | Cozy peaceful tree-shaded corner of a well-kept memorial lawn, soft dappled sunlight filtering through acacia trees onto neat green grass and simple stone border, calm inviting photography, no text, no people |

## 2. Headstone Materials (3 required images)

Recommended size: `480 x 360` px (4:3 PNG).

| # | Headstone | Exact filename | Suggested AI prompt |
| --- | --- | --- | --- |
| 6 | Granite (`GRANITE`) | `headstone-granite.png` | Studio product mockup of a polished dark charcoal granite upright headstone monument with gently arched top and beveled base resting on neat green grass, clean minimalist blank front face with subtle natural stone grain, bright soft daylight, no text |
| 7 | Marble (`MARBLE`) | `headstone-marble.png` | Studio product mockup of a classic sculpted pure white Carrara marble upright headstone monument with soft grey veining and elegant curved crest on manicured lawn, warm sunlit studio clarity, blank front face, no text |
| 8 | Bronze Plaque (`BRONZE_PLAQUE`) | `headstone-bronze.png` | Studio product mockup of a flush-mounted heritage cast bronze memorial lawn plaque set in a beveled granite border on trimmed green grass, warm antique metallic sheen with subtle decorative border trim, blank center, bright soft daylight, no text |

## 3. Add-On Upsells (5 required images)

Recommended size: `480 x 360` px (4:3 PNG).
These pair the playful Jollibye fast-food menu pun with a real, appetizingly presented memorial item.

| # | Add-On (What it actually is) | Exact filename | Suggested AI prompt |
| --- | --- | --- | --- |
| 9 | Jolly Spook-ghetti (Fresh Floral Arrangement) | `addon-spookghetti.png` | Commercial studio product photo of a vibrant festive floral bouquet and red-and-gold flower wreath in a clean ceramic memorial vase on a warm cream background, bright studio lighting, cheerful modern product photography, no text |
| 10 | Rest in Peach Mango Pie (Memorial Candle Set) | `addon-peachpie.png` | Commercial studio product photo of an elegant pair of golden peach-tinted glass memorial vigil candles glowing softly inside warm brass wind-guard lanterns on a clean cream background, cozy inviting studio lighting, no text |
| 11 | Burial Steak (Lifetime Lawn Care) | `addon-burialsteak.png` | Commercial studio product photo of a pristine square patch of lush manicured emerald lawn grass with tiny white blossoms, polished garden shears and a gleaming brass watering can beside it on a clean cream background, bright studio lighting, no text |
| 12 | Tomb-burger (Ceramic Photo Plate) | `addon-tombburger.png` | Commercial studio product photo of an oval glazed porcelain memorial portrait frame with a warm gold rim resting on a small stone display stand against a clean cream background, soft studio lighting, blank silhouette inside frame, no text |
| 13 | Coffinjoy Bucket (Family Visit Bench) | `addon-coffinjoy.png` | Commercial studio product photo of a warm carved light-stone and teak garden memorial bench sized for family visits, styled neatly on a patch of soft grass against a clean cream background, welcoming sunlit product photography, no text |

## 4. Optional Home Hero Cards (2 optional images)

Recommended size: `640 x 360` px (16:9 PNG).
If omitted, the Home screen automatically uses `section-hill.png` / `section-famt.png` or the built-in pure-Java artwork.

| # | Home Tile | Exact filename | Suggested AI prompt |
| --- | --- | --- | --- |
| 14 | Single Plot Hero (`Browse Plots`) | `hero-single-plot.png` | Bright inviting wide shot of a sunlit Filipino memorial park pathway surrounded by lush green lawns, tropical trees, and blue sky with soft clouds, warm welcoming commercial banner photography, no text, no people |
| 15 | Family Deal Hero (`Family Meal Deal`) | `hero-family-deal.png` | Wide sunlit garden terrace with a row of manicured adjacent green memorial lawn spaces beside a shaded stone bench and flowering trees, warm golden afternoon light, peaceful family estate feel, no text, no people |
