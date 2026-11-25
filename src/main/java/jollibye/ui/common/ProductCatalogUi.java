package jollibye.ui.common;

import javafx.scene.Node;
import jollibye.domain.AddOn;
import jollibye.domain.Headstone;

import java.util.List;

/**
 * UI-only product descriptions, highlights, and image mapping for the Jollibye POS kiosk.
 * Automatically uses AI-generated PNGs when present under /jollibye/images/ and falls back
 * to pure-Java ProductArtwork previews otherwise.
 */
public final class ProductCatalogUi {
    private ProductCatalogUi() {
    }

    public static SectionMeta section(String sectionId) {
        return switch (sectionId) {
            case "HILL" -> new SectionMeta(
                    Images.SECTION_HILL, "Best View", "badge-gold",
                    "Elevated hillside terraces with a panoramic sunrise vista.",
                    List.of("2.5m x 1.2m prime elevated lot", "Paved stone walkway access", "Includes perpetual lawn care"));
            case "GRDN" -> new SectionMeta(
                    Images.SECTION_GRDN, "Best Seller", "badge-approved",
                    "Blooming botanical paths lined with tropical flowers.",
                    List.of("2.2m x 1.0m garden-view lot", "Surrounded by seasonal blooms", "Shaded visitor benches nearby"));
            case "SUNR" -> new SectionMeta(
                    Images.SECTION_SUNR, "Most Requested", "badge-sold-out",
                    "Open golden-hour meadow bathed in warm morning light.",
                    List.of("2.3m x 1.1m east-facing lot", "Direct sunrise exposure", "Wide manicured grass lawn"));
            case "FAMT" -> new SectionMeta(
                    Images.SECTION_FAMT, "Family Pick", "badge-gold",
                    "Spacious terraced lawn built for connected family bundles.",
                    List.of("2 to 6 adjacent plots per row", "10% off base price for 3+ plots", "Shaded family pavilion nearby"));
            case "QUIE" -> new SectionMeta(
                    Images.SECTION_QUIE, "Value Pick", "badge-sample",
                    "Peaceful acacia-shaded nook at our friendliest price.",
                    List.of("2.0m x 1.0m serene shaded lot", "Dappled tree cover all day", "Easy ground-level access"));
            default -> new SectionMeta(
                    Images.SECTION_GRDN, "Featured", "badge-sample",
                    "Well-kept memorial lawn with clear row-by-row access.",
                    List.of("Standard memorial lawn lot", "Paved pathway access", "Perpetual ground upkeep"));
        };
    }

    public static HeadstoneMeta headstone(Headstone headstone) {
        return switch (headstone) {
            case GRANITE -> new HeadstoneMeta(
                    Images.HEADSTONE_GRANITE, "Most Popular",
                    "Polished dark charcoal upright stone with crisp silver engraving.");
            case MARBLE -> new HeadstoneMeta(
                    Images.HEADSTONE_MARBLE, "Premium",
                    "Sculpted pure white veined marble monument with classic crest.");
            case BRONZE_PLAQUE -> new HeadstoneMeta(
                    Images.HEADSTONE_BRONZE, "Classic Value",
                    "Flush-mounted antique cast bronze tablet with raised gold trim.");
        };
    }

    public static AddOnMeta addOn(AddOn addOn) {
        return switch (addOn) {
            case JOLLY_SPOOK_GHETTI -> new AddOnMeta(
                    Images.ADDON_SPOOKGHETTI, "Fresh Floral Arrangement",
                    "Bright red-and-gold seasonal flowers arranged at the plot.");
            case REST_IN_PEACH_MANGO_PIE -> new AddOnMeta(
                    Images.ADDON_PEACHPIE, "Memorial Candle Set",
                    "Pair of golden peach-tinted vigil candles with brass wind guards.");
            case BURIAL_STEAK -> new AddOnMeta(
                    Images.ADDON_BURIALSTEAK, "Lifetime Lawn Care",
                    "Year-round grass trimming, edging, and stone cleaning forever.");
            case TOMB_BURGER -> new AddOnMeta(
                    Images.ADDON_TOMBBURGER, "Ceramic Photo Plate",
                    "Weatherproof glazed porcelain portrait mounted on the marker.");
            case COFFINJOY_BUCKET -> new AddOnMeta(
                    Images.ADDON_COFFINJOY, "Family Visit Bench",
                    "Dedicated carved stone-and-wood bench beside the resting spot.");
        };
    }

    public static Node sectionVisual(String sectionId, double width, double height, double radius) {
        var photo = Images.coverFrame(section(sectionId).imagePath(), width, height, radius);
        return photo != null ? photo : ProductArtwork.sectionArt(sectionId, width, height, radius);
    }

    public static Node headstoneVisual(Headstone headstone, double width, double height, double radius) {
        var photo = Images.coverFrame(headstone(headstone).imagePath(), width, height, radius);
        return photo != null ? photo : ProductArtwork.headstoneArt(headstone, width, height, radius);
    }

    public static Node addOnVisual(AddOn addOn, double width, double height, double radius) {
        var photo = Images.coverFrame(addOn(addOn).imagePath(), width, height, radius);
        return photo != null ? photo : ProductArtwork.addOnArt(addOn, width, height, radius);
    }

    public static Node heroVisual(boolean familyDeal, double width, double height, double radius) {
        String primary = familyDeal ? Images.HERO_FAMILY_DEAL : Images.HERO_SINGLE_PLOT;
        var photo = Images.coverFrame(primary, width, height, radius);
        if (photo != null) {
            return photo;
        }
        String fallbackImg = familyDeal ? Images.SECTION_FAMT : Images.SECTION_HILL;
        var secPhoto = Images.coverFrame(fallbackImg, width, height, radius);
        if (secPhoto != null) {
            return secPhoto;
        }
        return ProductArtwork.sectionArt(familyDeal ? "FAMT" : "HILL", width, height, radius);
    }

    public record SectionMeta(String imagePath, String badgeText, String badgeStyle, String tagline, List<String> highlights) {
    }

    public record HeadstoneMeta(String imagePath, String badgeText, String summary) {
    }

    public record AddOnMeta(String imagePath, String realItem, String summary) {
    }
}
