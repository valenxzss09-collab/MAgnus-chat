package com.example.magnuschat;

import net.neoforged.fml.common.Mod;

@Mod(MagnusChat.MODID)
public class MagnusChat {
    public static final String MODID = "magnuschat";

    /** Raio (em blocos) em que o chat normal e ouvido. */
    public static final double RADIUS = 24.0;

    public MagnusChat() {
        // Tudo e registrado via @EventBusSubscriber em ChatEvents.
    }
}
