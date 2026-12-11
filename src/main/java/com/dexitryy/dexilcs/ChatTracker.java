package com.dexitryy.dexilcs;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Counts a crate only when the server message looks like:
 *   "<yourname> just found a loot crate! There are 20 remaining."
 * and <yourname> matches the configured username (default: Dexitryy).
 */
public final class ChatTracker {
    private static final Pattern CRATE = Pattern.compile(
            "(?<![A-Za-z0-9_])([A-Za-z0-9_]{3,16}) just found a loot crate!\\s*There (?:is|are) ([\\d,]+) remaining",
            Pattern.CASE_INSENSITIVE);

    private static String lastRaw = "";
    private static long lastTime = 0;

    private ChatTracker() {}

    public static void handle(Text message) {
        String raw = message.getString().replaceAll("\u00A7.", "").trim();
        Matcher m = CRATE.matcher(raw);
        if (!m.find()) {
            return;
        }
        if (!m.group(1).equalsIgnoreCase(CrateData.getUsername())) {
            return;
        }

        // Ignore the exact same line arriving twice within 1.5s (duplicate packets).
        long now = System.currentTimeMillis();
        if (raw.equals(lastRaw) && now - lastTime < 1500) {
            return;
        }
        lastRaw = raw;
        lastTime = now;

        CrateData.add(1);

        MinecraftClient mc = MinecraftClient.getInstance();
        if (CrateData.isNotify() && mc.player != null) {
            mc.player.sendMessage(
                    Text.literal("Loot crate counted! Total: ").formatted(Formatting.AQUA)
                            .append(Text.literal(Long.toString(CrateData.getTotal()))
                                    .formatted(Formatting.GOLD, Formatting.BOLD)),
                    true);
        }
    }
}
