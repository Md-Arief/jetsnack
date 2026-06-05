package com.jetsnack.app.data;

import java.util.List;
import java.util.Map;

/**
 * Cart labels and preloaded order data from JetSnack {@code SnackRepo.cart} / {@code Cart.kt}.
 */
public final class CartData {

    public static final String ORDER_HEADER_FRAGMENT = "Order";
    public static final String SUMMARY_HEADER = "Summary";
    public static final String SUBTOTAL_LABEL = "Subtotal";
    public static final String SHIPPING_LABEL = "Shipping";
    public static final String TOTAL_LABEL = "Total";
    public static final String CHECKOUT_BUTTON = "Checkout";
    public static final String QTY_LABEL = "Qty";

    /** Preloaded cart lines: Gingerbread x2, Ice Cream Sandwich x3, KitKat x1. */
    public static final List<String> PRELOADED_SNACKS = List.of(
            "Gingerbread",
            "Ice Cream Sandwich",
            "KitKat");

    public static final Map<String, String> INITIAL_QUANTITIES = Map.of(
            "Gingerbread", "2",
            "Ice Cream Sandwich", "3",
            "KitKat", "1");

    public static final String PRIMARY_CART_ITEM = "Gingerbread";

    public static final String GINGERBREAD_QTY_DEFAULT = "2";
    public static final String GINGERBREAD_QTY_AFTER_INCREASE = "3";
    public static final String GINGERBREAD_QTY_AFTER_DECREASE = "1";

    /** Fixed shipping in JetSnack {@code SummaryItem} (369 cents). */
    public static final String SHIPPING_AMOUNT = "₹3.69";

    private CartData() {
    }
}
