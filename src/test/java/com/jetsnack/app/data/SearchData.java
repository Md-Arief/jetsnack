package com.jetsnack.app.data;

import java.util.List;

/**
 * Search tab labels and static content from JetSnack {@code SearchRepo} / {@code Search.kt}.
 */
public final class SearchData {

    public static final String SEARCH_HINT = "Search Jetsnack";
    public static final String CATEGORIES_HEADER = "Categories";
    public static final String LIFESTYLES_HEADER = "Lifestyles";
    public static final String RECENT_SEARCHES_HEADER = "Recent searches";
    public static final String POPULAR_SEARCHES_HEADER = "Popular searches";

    public static final List<String> CATEGORY_TILES = List.of(
            "Chips & crackers",
            "Fruit snacks",
            "Desserts",
            "Nuts");

    public static final List<String> LIFESTYLE_TILES = List.of(
            "Organic",
            "Gluten Free",
            "Paleo",
            "Vegan");

    public static final List<String> RECENT_SEARCH_TERMS = List.of(
            "Cheese",
            "Apple Sauce");

    public static final List<String> POPULAR_SEARCH_TERMS = List.of(
            "Organic",
            "Gluten Free",
            "Paleo");

    public static final String VALID_SEARCH_TERM = "Apple Sauce";
    /** Display name from {@code Snack.kt} (search is case-insensitive). */
    public static final String VALID_SEARCH_RESULT_SNACK = "Apple sauce";
    public static final String VALID_SEARCH_TAGLINE = "A tag line";
    public static final String VALID_SEARCH_PRICE = "₹2.99";
    public static final int VALID_SEARCH_RESULT_COUNT = 1;
    public static final String VALID_SEARCH_COUNT_LABEL = "1 items";

    public static final String NO_RESULTS_TERM = "organix";
    /** Empty-state title (curly quotes around term as shown on device). */
    public static final String NO_RESULTS_MESSAGE = "No matches for \u201corganix\u201d";
    public static final String NO_RESULTS_SUGGESTED_TEXT = "Try broadening your search";

    private SearchData() {
    }
}
