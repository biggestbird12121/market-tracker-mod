package com.example.markettracker;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PriceParser {
    // Matches $1,500  $1.5K  $2M  $3.2B
    private static final Pattern P = Pattern.compile("\\$\\s*([\\d,]+(?:\\.\\d+)?)\\s*([kKmMbB])?");

    /** Total listing price from the item's lore, if it has a price line. */
    public static OptionalDouble listingPrice(ItemStack stack) {
        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return OptionalDouble.empty();
        for (Component line : lore.lines()) {
            String s = line.getString();
            if (!s.toLowerCase().contains(Config.PRICE_LINE_KEYWORD)) continue;
            Matcher m = P.matcher(s);
            if (m.find()) {
                double v = Double.parseDouble(m.group(1).replace(",", ""));
                String suf = m.group(2);
                if (suf != null) {
                    switch (Character.toLowerCase(suf.charAt(0))) {
                        case 'k' -> v *= 1_000;
                        case 'm' -> v *= 1_000_000;
                        case 'b' -> v *= 1_000_000_000;
                    }
                }
                return OptionalDouble.of(v);
            }
        }
        return OptionalDouble.empty();
    }

    /** Price per single item (assumes listing price is for the whole stack). */
    public static OptionalDouble unitPrice(ItemStack stack) {
        OptionalDouble total = listingPrice(stack);
        if (total.isEmpty() || stack.getCount() <= 0) return OptionalDouble.empty();
        return OptionalDouble.of(total.getAsDouble() / stack.getCount());
    }

    /** Enchanted items get their own bucket so they don't skew plain-item prices. */
    public static String key(ItemStack stack) {
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return stack.isEnchanted() ? id + "+ench" : id;
    }

    public static String fmt(double v) {
        if (v >= 1_000_000_000) return String.format("$%.2fB", v / 1_000_000_000);
        if (v >= 1_000_000) return String.format("$%.2fM", v / 1_000_000);
        if (v >= 1_000) return String.format("$%.2fK", v / 1_000);
        return String.format("$%.2f", v);
    }
    private PriceParser() {}
}
