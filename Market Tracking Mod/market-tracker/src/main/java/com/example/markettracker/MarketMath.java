package com.example.markettracker;

import net.minecraft.world.item.ItemStack;

import java.util.OptionalDouble;

public final class MarketMath {
    /** What you actually pocket after the sales tax. */
    public static double afterTax(double sellPrice) { return sellPrice * (1.0 - Config.TAX); }

    /**
     * Net profit % of buying this listing and relisting at the median price,
     * after tax. Null if we lack data or it's not a priced listing.
     */
    public static Double flipProfitPct(ItemStack stack) {
        OptionalDouble unit = PriceParser.unitPrice(stack);
        if (unit.isEmpty() || unit.getAsDouble() <= 0) return null;
        OptionalDouble med = PriceDatabase.median(PriceParser.key(stack));
        if (med.isEmpty()) return null;
        double net = afterTax(med.getAsDouble()) - unit.getAsDouble();
        return net / unit.getAsDouble() * 100.0;
    }

    /** Smallest relist price that breaks even after tax on a given cost. */
    public static double breakEvenSell(double cost) { return cost / (1.0 - Config.TAX); }
    private MarketMath() {}
}
