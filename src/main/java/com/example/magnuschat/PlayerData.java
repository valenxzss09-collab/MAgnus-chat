package com.example.magnuschat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Guarda cor do chat e modo global no NBT persistente do jogador (sobrevive a relogar e a morrer). */
public final class PlayerData {
    public static final String KEY = MagnusChat.MODID;
    private static final int TAG_COMPOUND = 10;

    private PlayerData() {}

    private static CompoundTag tag(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(KEY, TAG_COMPOUND)) {
            root.put(KEY, new CompoundTag());
        }
        return root.getCompound(KEY);
    }

    public static String getColor(ServerPlayer p) {
        CompoundTag t = tag(p);
        return t.contains("color") ? t.getString("color") : ChatColors.DEFAULT;
    }

    public static void setColor(ServerPlayer p, String color) {
        tag(p).putString("color", color);
    }

    public static boolean isGlobal(ServerPlayer p) {
        return tag(p).getBoolean("global");
    }

    public static void setGlobal(ServerPlayer p, boolean on) {
        tag(p).putBoolean("global", on);
    }
}
