package com.nullpacket.nulladblocker;

import android.content.Context;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class DomainFilter {
    private final Set<String> blocklist = new HashSet<>();
    private final Set<String> allowlist = new HashSet<>();
    private long blockedCount = 0;

    public void loadFromAssets(Context context, String assetName) {
        blocklist.clear();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getAssets().open(assetName)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String clean = normalize(line);
                if (!clean.isEmpty() && !clean.startsWith("#")) {
                    blocklist.add(clean);
                }
            }
        } catch (IOException ignored) {
        }
    }

    public void addAllow(String host) {
        String clean = normalize(host);
        if (!clean.isEmpty()) {
            allowlist.add(clean);
        }
    }

    public synchronized boolean shouldBlock(String rawHost) {
        String host = normalize(rawHost);
        if (host.isEmpty()) return false;
        if (matchesSuffix(host, allowlist)) return false;

        if (matchesSuffix(host, blocklist)) {
            blockedCount++;
            return true;
        }
        return false;
    }

    public synchronized long getBlockedCount() {
        return blockedCount;
    }

    private boolean matchesSuffix(String host, Set<String> rules) {
        for (String rule : rules) {
            if (host.equals(rule) || host.endsWith("." + rule)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String input) {
        if (input == null) return "";
        String s = input.trim().toLowerCase(Locale.ROOT);
        while (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }
}
