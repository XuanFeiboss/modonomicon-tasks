package com.xuanfeiboss.modonomicon_tasks.client;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Client cache of the live values sent by {@link com.xuanfeiboss.modonomicon_tasks.sidebar.SidebarDataRegistry}. */
public final class SidebarClientData {
    private static volatile Map<String, String> values = Map.of();

    private SidebarClientData() {
    }

    public static void update(Map<String, String> next) {
        values = next == null ? Map.of() : Map.copyOf(new HashMap<>(next));
    }

    public static void clear() {
        values = Map.of();
    }

    /**
     * Looks up a live provider value. Returns null when the provider has no value (missing, not
     * registered yet or returned null), in which case callers should show the entry's static value.
     */
    @Nullable
    public static String get(String rawProvider, @Nullable String defaultNamespace) {
        if (rawProvider == null || rawProvider.isBlank()) {
            return null;
        }
        Map<String, String> snapshot = values;
        String raw = rawProvider.trim();
        if (snapshot.containsKey(raw)) {
            return snapshot.get(raw);
        }
        if (raw.indexOf(':') >= 0) {
            ResourceLocation parsed = ResourceLocation.tryParse(raw);
            return parsed == null ? null : snapshot.get(parsed.toString());
        }
        if (defaultNamespace != null && !defaultNamespace.isBlank()) {
            String namespaced = defaultNamespace + ":" + raw;
            if (snapshot.containsKey(namespaced)) {
                return snapshot.get(namespaced);
            }
        }
        return snapshot.get(ModonomiconTasks.MOD_ID + ":" + raw);
    }
}
