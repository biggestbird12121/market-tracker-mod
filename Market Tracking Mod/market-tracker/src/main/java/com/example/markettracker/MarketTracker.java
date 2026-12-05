package com.example.markettracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.OptionalDouble;
import java.util.Set;

public class MarketTracker implements ClientModInitializer {
    private static final Set<String> seen = new HashSet<>();
    private int tick = 0;
    private Screen lastReported = null;

    @Override
    public void onInitializeClient() {
        PriceDatabase.load();

        // Read-only: scan open chest-style menus (e.g. /ah) and log prices.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tick++;
            if (tick % 6000 == 0) PriceDatabase.save(); // every 5 min
            if (tick % 20 != 0) return;
            if (!(client.screen instanceof AbstractContainerScreen<?> screen)) return;
            if (seen.size() > 20000) seen.clear();
            int items = 0, withLore = 0, priced = 0;
            for (Slot slot : screen.getMenu().slots) {
                if (slot.container instanceof Inventory) continue;
                ItemStack st = slot.getItem();
                if (st.isEmpty()) continue;
                items++;
                if (st.get(DataComponents.LORE) != null) withLore++;
                OptionalDouble unit = PriceParser.unitPrice(st);
                if (unit.isEmpty()) continue;
                priced++;
                String key = PriceParser.key(st);
                String sig = key + "|" + PriceParser.listingPrice(st).getAsDouble() + "|" + st.getCount();
                if (seen.add(sig)) PriceDatabase.record(key, unit.getAsDouble());
            }
            // Debug: one chat message per opened menu so you can see what the mod sees.
            if (Config.DEBUG && items > 0 && lastReported != client.screen) {
                lastReported = client.screen;
                if (client.player != null)
                    client.player.displayClientMessage(Component.literal("[MarketTracker] "
                            + screen.getClass().getSimpleName() + ": " + items + " items, "
                            + withLore + " with lore, " + priced + " priced"), false);
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> PriceDatabase.save());

        ItemTooltipCallback.EVENT.register((stack, ctx, flag, lines) -> {
            if (stack.isEmpty()) return;
            String key = PriceParser.key(stack);
            OptionalDouble med = PriceDatabase.median(key);
            int n = PriceDatabase.samples(key);
            if (n == 0) return;

            lines.add(Component.literal("-- Market Tracker --").withStyle(ChatFormatting.DARK_AQUA));
            if (med.isEmpty()) {
                lines.add(Component.literal("Need more data (" + n + "/" + Config.MIN_SAMPLES + " samples)")
                        .withStyle(ChatFormatting.GRAY));
                return;
            }
            double m = med.getAsDouble();
            lines.add(Component.literal("Median: " + PriceParser.fmt(m) + " ea  (" + n + " samples)")
                    .withStyle(ChatFormatting.AQUA));
            lines.add(Component.literal("Low/High: " + PriceParser.fmt(PriceDatabase.low(key).orElse(0))
                    + " / " + PriceParser.fmt(PriceDatabase.high(key).orElse(0))).withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("You keep after " + (int) (Config.TAX * 100) + "% tax: "
                    + PriceParser.fmt(MarketMath.afterTax(m)) + " ea").withStyle(ChatFormatting.GREEN));
            if (stack.getCount() > 1)
                lines.add(Component.literal("Stack of " + stack.getCount() + " nets: "
                        + PriceParser.fmt(MarketMath.afterTax(m) * stack.getCount())).withStyle(ChatFormatting.GREEN));

            // If this is a listing, show flip profit
            OptionalDouble unit = PriceParser.unitPrice(stack);
            if (unit.isPresent()) {
                Double pct = MarketMath.flipProfitPct(stack);
                if (pct != null) {
                    double profitEach = MarketMath.afterTax(m) - unit.getAsDouble();
                    lines.add(Component.literal(String.format("Flip profit: %s ea (%.1f%%)",
                            PriceParser.fmt(profitEach), pct))
                            .withStyle(pct > 0 ? ChatFormatting.GREEN : ChatFormatting.RED));
                    lines.add(Component.literal("Break-even relist: "
                            + PriceParser.fmt(MarketMath.breakEvenSell(unit.getAsDouble())) + " ea")
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        });
    }
}
