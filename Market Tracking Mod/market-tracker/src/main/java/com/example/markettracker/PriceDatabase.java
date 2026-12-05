package com.example.markettracker;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class PriceDatabase {
    private static final Gson GSON = new GsonBuilder().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("markettracker-prices.json");
    private static Map<String, List<Double>> data = new HashMap<>();
    private static boolean dirty = false;

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Map<String, List<Double>> m = GSON.fromJson(Files.readString(FILE),
                        new TypeToken<Map<String, List<Double>>>() {}.getType());
                if (m != null) data = m;
            }
        } catch (Exception e) { System.err.println("[MarketTracker] load failed: " + e); }
    }

    public static void save() {
        if (!dirty) return;
        try { Files.writeString(FILE, GSON.toJson(data)); dirty = false; }
        catch (IOException e) { System.err.println("[MarketTracker] save failed: " + e); }
    }

    public static void record(String key, double unitPrice) {
        List<Double> l = data.computeIfAbsent(key, k -> new ArrayList<>());
        l.add(unitPrice);
        while (l.size() > Config.MAX_SAMPLES) l.remove(0);
        dirty = true;
    }

    public static int samples(String key) {
        List<Double> l = data.get(key);
        return l == null ? 0 : l.size();
    }

    /** Median is used instead of mean so troll listings don't wreck it. */
    public static OptionalDouble median(String key) {
        List<Double> l = data.get(key);
        if (l == null || l.size() < Config.MIN_SAMPLES) return OptionalDouble.empty();
        List<Double> s = new ArrayList<>(l);
        Collections.sort(s);
        int n = s.size();
        return OptionalDouble.of(n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2.0);
    }

    public static OptionalDouble low(String key) {
        List<Double> l = data.get(key);
        return (l == null || l.isEmpty()) ? OptionalDouble.empty() : OptionalDouble.of(Collections.min(l));
    }
    public static OptionalDouble high(String key) {
        List<Double> l = data.get(key);
        return (l == null || l.isEmpty()) ? OptionalDouble.empty() : OptionalDouble.of(Collections.max(l));
    }
    private PriceDatabase() {}
}
