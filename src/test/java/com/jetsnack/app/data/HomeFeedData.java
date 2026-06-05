package com.jetsnack.app.data;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Snacks per home feed section (from JetSnack {@code SnackRepo} / {@code SnackCollection.kt}).
 * <p>
 * Popular and Newly Added use snacks.subList(14, 19) — Chips, Pretzels, Smoothies, Popcorn, Almonds.
 * Android's picks, WFH favourites, and Only on Jetsnack use snacks.subList(0, 13) — Cupcake … Oreo.
 */
public final class HomeFeedData {

    private static final Map<String, List<String>> SNACKS_BY_CATEGORY = new LinkedHashMap<>();

    static {
        SNACKS_BY_CATEGORY.put("Android", List.of("Cupcake", "Donut", "Oreo"));
        SNACKS_BY_CATEGORY.put("Popular on Jetsnack", List.of("Chips", "Pretzels", "Smoothies", "Popcorn", "Almonds"));
        SNACKS_BY_CATEGORY.put("WFH", List.of("Cupcake", "Donut", "Gingerbread", "Oreo"));
        SNACKS_BY_CATEGORY.put("Newly Added", List.of("Chips", "Pretzels", "Smoothies", "Popcorn", "Almonds"));
        SNACKS_BY_CATEGORY.put("Only on Jetsnack", List.of("Cupcake", "KitKat", "Nougat", "Oreo"));
    }

    private HomeFeedData() {
    }

    public static List<String> expectedSnacksFor(String categoryHeadingFragment) {
        for (Map.Entry<String, List<String>> entry : SNACKS_BY_CATEGORY.entrySet()) {
            if (categoryHeadingFragment.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        return List.of();
    }
}
