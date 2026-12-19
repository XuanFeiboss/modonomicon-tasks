package com.xuanfeiboss.modonomicon_tasks.condition;

import com.klikli_dev.modonomicon.bookstate.BookStatesSaveData;
import com.klikli_dev.modonomicon.bookstate.BookUnlockStateManager;
import com.klikli_dev.modonomicon.bookstate.BookUnlockStates;
import com.klikli_dev.modonomicon.book.conditions.context.BookConditionContext;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.script.ConditionContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * Registry for script-defined unlock condition predicates. Pure Java on purpose so regular
 * game code (condition loading, tick evaluation) never touches KubeJS classes.
 */
public final class ScriptConditionRegistry {
    private record Entry(@Nullable String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate) {
    }

    private static final Map<ResourceLocation, Entry> CONDITIONS = new LinkedHashMap<>();
    private static final Set<ResourceLocation> WARNED_MISSING = new HashSet<>();

    private ScriptConditionRegistry() {
    }

    public static synchronized boolean register(ResourceLocation id, @Nullable String tooltip, BiPredicate<ServerPlayer, ConditionContext> predicate) {
        if (id == null || predicate == null) {
            return false;
        }
        String cleanTooltip = tooltip == null || tooltip.isBlank() ? null : tooltip;
        CONDITIONS.put(id, new Entry(cleanTooltip, predicate));
        WARNED_MISSING.remove(id);
        ModonomiconTasks.LOG.info("Registered KubeJS unlock condition '{}'", id);
        return true;
    }

    public static boolean registerSimple(ResourceLocation id, Predicate<ServerPlayer> predicate) {
        if (predicate == null) {
            return false;
        }
        return register(id, null, (player, context) -> predicate.test(player));
    }

    public static synchronized boolean unregister(ResourceLocation id) {
        if (id == null) {
            return false;
        }
        return CONDITIONS.remove(id) != null;
    }

    public static synchronized boolean has(ResourceLocation id) {
        return CONDITIONS.containsKey(id);
    }

    @Nullable
    public static synchronized String getTooltip(ResourceLocation id) {
        Entry entry = CONDITIONS.get(id);
        return entry == null ? null : entry.tooltip();
    }

    public static synchronized List<ResourceLocation> ids() {
        List<ResourceLocation> ids = new ArrayList<>(CONDITIONS.keySet());
        ids.sort(Comparator.comparing(ResourceLocation::toString));
        return ids;
    }

    public static synchronized boolean hasConditions() {
        return !CONDITIONS.isEmpty();
    }

    public static synchronized void clear() {
        CONDITIONS.clear();
        WARNED_MISSING.clear();
    }

    public static boolean test(ResourceLocation id, BookConditionContext context, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        Entry entry;
        synchronized (ScriptConditionRegistry.class) {
            entry = CONDITIONS.get(id);
            if (entry == null && WARNED_MISSING.add(id)) {
                ModonomiconTasks.LOG.warn("KJS unlock condition '{}' is not registered (did the script fail to load?)", id);
            }
        }
        if (entry == null) {
            return false;
        }
        try {
            return entry.predicate().test(serverPlayer, ConditionContext.from(context));
        } catch (Throwable t) {
            ModonomiconTasks.LOG.error("KJS unlock condition '{}' threw an error", id, t);
            return false;
        }
    }

    /**
     * Re-evaluates Modonomicon unlock states and only sends a sync packet when something changed.
     * Used by the periodic tick refresh so script conditions like "has item" unlock pages promptly.
     */
    public static void updateUnlockIfChanged(ServerPlayer player) {
        if (player == null || player.getServer() == null || !BookDataManager.get().areBooksBuilt()) {
            return;
        }
        BookUnlockStateManager manager = BookUnlockStateManager.get();
        BookStatesSaveData saveData = manager.saveData;
        if (saveData == null) {
            manager.updateAndSyncFor(player);
            return;
        }
        BookUnlockStates states = saveData.getUnlockStates(player.getUUID());
        String before = fingerprint(states);
        states.update(player);
        String after = fingerprint(states);
        if (!before.equals(after)) {
            saveData.setDirty();
            manager.syncFor(player);
        }
    }

    private static String fingerprint(BookUnlockStates states) {
        StringBuilder sb = new StringBuilder(128);
        appendMap(sb, "r", states.readEntries);
        appendPages(sb, states.unlockedPages);
        appendMap(sb, "e", states.unlockedEntries);
        appendMap(sb, "c", states.unlockedCategories);
        return sb.toString();
    }

    private static void appendMap(StringBuilder sb, String tag, Map<ResourceLocation, ? extends java.util.Collection<ResourceLocation>> map) {
        if (map == null) {
            return;
        }
        sb.append(tag).append('{');
        List<Map.Entry<ResourceLocation, ? extends java.util.Collection<ResourceLocation>>> entries = new ArrayList<>(map.entrySet());
        entries.sort(Comparator.comparing(e -> e.getKey().toString()));
        for (var entry : entries) {
            sb.append(entry.getKey()).append('=');
            List<String> values = new ArrayList<>();
            for (ResourceLocation value : entry.getValue()) {
                values.add(value.toString());
            }
            values.sort(Comparator.naturalOrder());
            sb.append(values).append(';');
        }
        sb.append('}');
    }

    private static void appendPages(StringBuilder sb, Map<ResourceLocation, Map<ResourceLocation, Set<Integer>>> map) {
        if (map == null) {
            return;
        }
        sb.append("p{");
        List<ResourceLocation> books = new ArrayList<>(map.keySet());
        books.sort(Comparator.comparing(ResourceLocation::toString));
        for (ResourceLocation bookId : books) {
            sb.append(bookId).append('[');
            Map<ResourceLocation, Set<Integer>> entries = map.get(bookId);
            List<ResourceLocation> entryIds = new ArrayList<>(entries.keySet());
            entryIds.sort(Comparator.comparing(ResourceLocation::toString));
            for (ResourceLocation entryId : entryIds) {
                List<Integer> pages = new ArrayList<>(entries.get(entryId));
                pages.sort(Comparator.naturalOrder());
                sb.append(entryId).append('=').append(pages).append(';');
            }
            sb.append(']');
        }
        sb.append('}');
    }
}
