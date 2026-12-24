package com.xuanfeiboss.modonomicon_tasks.sidebar;

import com.xuanfeiboss.modonomicon_tasks.ModonomiconTasks;
import com.xuanfeiboss.modonomicon_tasks.network.ModNetwork;
import com.xuanfeiboss.modonomicon_tasks.network.SidebarDataSyncMessage;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side registry for KubeJS live sidebar data providers.
 *
 * <p>A provider is a callback {@code player -> value}. Every {@value #SYNC_INTERVAL_TICKS} ticks the
 * server evaluates all providers for each online player and sends the resulting id -> text map to
 * that player's client when it changed. Sidebar entries referencing the provider id render the live
 * value; when a provider is missing or returns null the entry's static value is used as fallback.</p>
 */
public final class SidebarDataRegistry {
    public static final int SYNC_INTERVAL_TICKS = 10;
    private static final int MAX_VALUE_LENGTH = 512;

    @FunctionalInterface
    public interface Provider {
        /**
         * @return the value shown in the sidebar (String, Number, Boolean, Component or any object
         *         whose {@code toString()} is meaningful), or null to fall back to the static value.
         */
        @Nullable
        Object get(ServerPlayer player);
    }

    private static final Map<ResourceLocation, Provider> PROVIDERS = new LinkedHashMap<>();
    private static final Map<UUID, Map<String, String>> LAST_SENT = new ConcurrentHashMap<>();

    private SidebarDataRegistry() {
    }

    public static synchronized boolean register(ResourceLocation id, Provider provider) {
        if (id == null || provider == null) {
            return false;
        }
        PROVIDERS.put(id, provider);
        ModonomiconTasks.LOG.info("Registered KubeJS sidebar data provider '{}'", id);
        return true;
    }

    public static synchronized boolean unregister(ResourceLocation id) {
        if (id == null) {
            return false;
        }
        return PROVIDERS.remove(id) != null;
    }

    public static synchronized boolean has(ResourceLocation id) {
        return id != null && PROVIDERS.containsKey(id);
    }

    public static synchronized List<ResourceLocation> ids() {
        List<ResourceLocation> ids = new ArrayList<>(PROVIDERS.keySet());
        ids.sort(Comparator.comparing(ResourceLocation::toString));
        return ids;
    }

    /** Clears providers and cached snapshots, e.g. when KubeJS server scripts are reloaded. */
    public static synchronized void clear() {
        // Keep LAST_SENT so the next tick can send an empty snapshot to clients that still show old values.
        PROVIDERS.clear();
    }

    /**
     * Kept for callers that notify about provider changes. The per-player diff in
     * {@link #onServerTick(MinecraftServer)} already reconciles added, removed and changed providers,
     * including clearing every client when the registry becomes empty.
     */
    public static void onProviderRegistryChanged() {
    }

    public static void clearPlayerCache(UUID playerId) {
        if (playerId != null) {
            LAST_SENT.remove(playerId);
        }
    }

    public static void clearAllCaches() {
        LAST_SENT.clear();
    }

    /** Evaluates providers and sends changed snapshots. Call from the server tick event. */
    public static void onServerTick(MinecraftServer server) {
        if (server == null || server.getTickCount() % SYNC_INTERVAL_TICKS != 0) {
            return;
        }
        List<Map.Entry<ResourceLocation, Provider>> snapshot;
        synchronized (SidebarDataRegistry.class) {
            if (PROVIDERS.isEmpty() && LAST_SENT.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(PROVIDERS.entrySet());
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.connection == null) {
                continue;
            }
            Map<String, String> values = new LinkedHashMap<>();
            for (Map.Entry<ResourceLocation, Provider> entry : snapshot) {
                String value = evaluate(entry.getKey(), entry.getValue(), player);
                if (value != null) {
                    values.put(entry.getKey().toString(), value);
                }
            }
            Map<String, String> previous = LAST_SENT.get(player.getUUID());
            if (snapshot.isEmpty() && previous == null) {
                continue;
            }
            if (previous != null && previous.equals(values)) {
                continue;
            }
            LAST_SENT.put(player.getUUID(), values);
            ModNetwork.sendToPlayer(player, new SidebarDataSyncMessage(values));
        }
        if (snapshot.isEmpty()) {
            // Every client that had cached values has now received the empty snapshot; stop scanning.
            LAST_SENT.clear();
        }
    }

    @Nullable
    private static String evaluate(ResourceLocation id, Provider provider, ServerPlayer player) {
        try {
            Object raw = provider.get(player);
            if (raw == null) {
                return null;
            }
            String text;
            if (raw instanceof Component component) {
                text = component.getString();
            } else if (raw instanceof Number number) {
                double d = number.doubleValue();
                if (Double.isFinite(d) && d == Math.rint(d) && Math.abs(d) < 1.0E15D) {
                    text = String.valueOf((long) d);
                } else {
                    text = number.toString();
                }
            } else {
                text = String.valueOf(raw);
            }
            if (text.length() > MAX_VALUE_LENGTH) {
                text = text.substring(0, MAX_VALUE_LENGTH);
            }
            return text;
        } catch (Throwable t) {
            if (ModonomiconTasks.LOG.isDebugEnabled()) {
                ModonomiconTasks.LOG.debug("KJS sidebar data provider '{}' threw an error", id, t);
            }
            return null;
        }
    }
}
