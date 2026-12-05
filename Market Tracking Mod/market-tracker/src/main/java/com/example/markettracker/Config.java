package com.example.markettracker;

/** Tweak these, then rebuild. */
public final class Config {
    /** Server sales tax taken from the seller. */
    public static final double TAX = 0.02;
    /** Need at least this many samples before a median is trusted. */
    public static final int MIN_SAMPLES = 5;
    /** Max samples kept per item. */
    public static final int MAX_SAMPLES = 300;
    /** Green border at or above this net profit %, yellow at or above HALF of it. */
    public static final double GOOD_PROFIT_PCT = 15.0;
    /** Lore line must contain this (case-insensitive) to be read as the listing price. */
    public static final String PRICE_LINE_KEYWORD = "price";
    /** Prints a one-line chat summary each time you open a menu. Set false once it works. */
    public static final boolean DEBUG = true;
    private Config() {}
}
