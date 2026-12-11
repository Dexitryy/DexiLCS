package com.dexitryy.dexilcs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stores the crate total on disk: .minecraft/config/dexilcs.json */
public final class CrateData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final long MAX = 999_999_999L;

    private static final class State {
        long total = 0;
        String username = "";      // blank = use the logged-in Minecraft name
        boolean notify = true;
        String usage = "ask";      // "ask", "yes" or "no"
        long seconds = 0;          // total time the mod has been loaded
        String installId = null;   // random id, not tied to your account
    }

    private static State state = new State();

    private CrateData() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("dexilcs.json");
    }

    public static void load() {
        Path p = path();
        if (Files.exists(p)) {
            try (Reader r = Files.newBufferedReader(p)) {
                State s = GSON.fromJson(r, State.class);
                if (s != null) {
                    state = s;
                }
            } catch (IOException | JsonParseException e) {
                DexiLCSClient.LOGGER.error("Could not read crate data, starting fresh", e);
            }
        }
        if (state.username == null) {
            state.username = "";
        }
        state.total = Math.max(0, Math.min(MAX, state.total));
        if (state.usage == null) {
            state.usage = "ask";
        }
        if (state.installId == null || state.installId.isBlank()) {
            state.installId = java.util.UUID.randomUUID().toString();
        }
        save();
    }

    public static void flush() {
        save();
    }

    public static void addSeconds(long s) {
        state.seconds += s; // saved by flush()
    }

    public static long getSeconds() {
        return state.seconds;
    }

    public static String getInstallId() {
        return state.installId;
    }

    public static String getUsage() {
        return state.usage;
    }

    public static boolean isUsageOn() {
        return "yes".equals(state.usage);
    }

    public static void setUsage(String value) {
        state.usage = value;
        save();
    }

    private static void save() {
        try (Writer w = Files.newBufferedWriter(path())) {
            GSON.toJson(state, w);
        } catch (IOException e) {
            DexiLCSClient.LOGGER.error("Could not save crate data", e);
        }
    }

    public static long getTotal() {
        return state.total;
    }

    public static void setTotal(long value) {
        state.total = Math.max(0, Math.min(MAX, value));
        save();
    }

    public static void add(long delta) {
        setTotal(state.total + delta);
    }

    public static String getUsername() {
        if (state.username != null && !state.username.isBlank()) {
            return state.username;
        }
        try {
            return net.minecraft.client.MinecraftClient.getInstance().getSession().getUsername();
        } catch (Exception e) {
            return "Dexitryy";
        }
    }

    public static void setUsername(String value) {
        state.username = value == null ? "" : value.trim();
        save();
    }

    public static boolean isNotify() {
        return state.notify;
    }

    public static void setNotify(boolean value) {
        state.notify = value;
        save();
    }
}
