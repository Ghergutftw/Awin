package com.example.awinplayground.entity;

import java.util.Locale;

/** Kinds of outstanding work shown in the dashboard's to-do list. */
public enum TodoType {
    EXPIRED_OFFERS("Remove %,d expired offers"),
    PRODUCT_CATEGORIES("Map %,d product categories"),
    COMMISSIONS("Validate %,d commissions"),
    APPLICATIONS("Review %,d applications");

    private final String titleTemplate;

    TodoType(String titleTemplate) {
        this.titleTemplate = titleTemplate;
    }

    public String title(int count) {
        // Fixed locale so thousands separators don't depend on the server's default locale.
        return String.format(Locale.UK, titleTemplate, count);
    }
}
