package com.example.magnuschat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class ChatColors {
    public static final String RAINBOW = "arcoiris";
    public static final String DEFAULT = "padrao";
    public static final int GLOBAL_RED = 0xFF3030;

    private static final int[] RAINBOW_SEQ = {
            0xFF0000, 0xFF7F00, 0xFFFF00, 0x00FF00, 0x00AAFF, 0x4B3BFF, 0x9B30FF
    };

    /** nome (sem acento) -> RGB */
    private static final Map<String, Integer> COLORS = new LinkedHashMap<>();
    static {
        COLORS.put("vermelho", 0xFF3030);
        COLORS.put("laranja", 0xFF8C1A);
        COLORS.put("amarelo", 0xFFEE33);
        COLORS.put("verde", 0x33DD33);
        COLORS.put("ciano", 0x33DDDD);
        COLORS.put("azul", 0x3377FF);
        COLORS.put("anil", 0x4B3BFF);
        COLORS.put("roxo", 0x9B30FF);
        COLORS.put("violeta", 0xBB66FF);
        COLORS.put("rosa", 0xFF77C8);
        COLORS.put("magenta", 0xFF33FF);
        COLORS.put("dourado", 0xFFC400);
        COLORS.put("cinza", 0xAAAAAA);
        COLORS.put("branco", 0xFFFFFF);
        COLORS.put(RAINBOW, 0);   // especial: cada letra de uma cor
        COLORS.put(DEFAULT, 0xFFFFFF);
    }

    private ChatColors() {}

    public static Iterable<String> names() {
        return COLORS.keySet();
    }

    /** Normaliza o que o jogador digitou: minusculo, sem acento, sem hifen/espaco. */
    public static String normalize(String in) {
        String s = Normalizer.normalize(in, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        s = s.toLowerCase(Locale.ROOT).replace("-", "").replace("_", "").replace(" ", "");
        if (s.equals("arcoiris") || s.equals("rainbow")) return RAINBOW;
        return s;
    }

    public static boolean exists(String normalized) {
        return COLORS.containsKey(normalized);
    }

    /** Pinta um texto com a cor escolhida (ou arco-iris letra por letra). */
    public static MutableComponent paint(String text, String colorName) {
        if (RAINBOW.equals(colorName)) {
            MutableComponent out = Component.empty();
            int i = 0;
            for (int cp : text.codePoints().toArray()) {
                out.append(Component.literal(new String(Character.toChars(cp)))
                        .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(RAINBOW_SEQ[i % RAINBOW_SEQ.length]))));
                if (!Character.isWhitespace(cp)) i++;
            }
            return out;
        }
        int rgb = COLORS.getOrDefault(colorName, 0xFFFFFF);
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }

    public static MutableComponent paintRgb(String text, int rgb) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb)));
    }
}
