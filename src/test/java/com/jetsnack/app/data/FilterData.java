package com.jetsnack.app.data;

import java.util.List;

/**
 * Filter labels from JetSnack {@code Filter.kt} / {@code strings.xml}.
 */
public final class FilterData {

    public static final List<String> PANEL_SECTIONS = List.of(
            "Sort", "Price", "Category", "Max Calories", "LifeStyle");

    public static final List<String> SORT_OPTIONS = List.of(
            "Android's favorite (default)",
            "Rating",
            "Alphabetical");

    public static final List<String> PRICE_OPTIONS = List.of("$", "$$", "$$$", "$$$$");

    public static final List<String> CATEGORY_OPTIONS = List.of(
            "Chips & crackers", "Fruit snacks", "Desserts", "Nuts");

    public static final List<String> LIFESTYLE_OPTIONS = List.of(
            "Organic", "Gluten-free", "Dairy-free", "Sweet", "Savory");

    /** Lifestyle shortcuts visible on home without horizontal scroll (JS_FILTER_007). */
    public static final List<String> HOME_FILTER_SHORTCUTS = List.of(
            "Organic", "Gluten-free", "Dairy-free");

    public static final String MAX_CALORIES_SECTION = "Max Calories";

    private FilterData() {
    }
}
