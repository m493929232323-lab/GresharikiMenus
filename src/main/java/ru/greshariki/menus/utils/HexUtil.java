package ru.greshariki.menus.utils;

import java.awt.Color;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class HexUtil {

    private HexUtil() {}

    // &x&r&r&g&g&b&b (формат DeluxeMenus/MineDown)
    private static final Pattern X_HEX = Pattern.compile("&x(?:&?([A-Fa-f0-9])){6}");
    // &#rrggbb
    private static final Pattern SHORT_HEX = Pattern.compile("[&§]#([A-Fa-f0-9]{6})");
    private static final Pattern LEGACY = Pattern.compile("[&§]([0-9a-fk-orA-FK-OR])");
    // <#rrggbb[:#rrggbb]>текст</#> — градиент (один цвет = просто заливка)
    private static final Pattern GRADIENT =
            Pattern.compile("<#([A-Fa-f0-9]{6})(?::#([A-Fa-f0-9]{6}))?>(.*?)</#>");

    public static String color(String input) {
        if (input == null) return null;
        String s = applyGradients(input);
        s = convertXHex(s);
        s = convertShortHex(s);
        s = LEGACY.matcher(s).replaceAll(m -> "§" + Character.toLowerCase(m.group(1).charAt(0)));
        return s;
    }

    private static String convertXHex(String s) {
        Matcher m = X_HEX.matcher(s);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            StringBuilder hex = new StringBuilder();
            for (char c : m.group().replace("&x", "").replace("&", "").replace("§", "").toCharArray())
                hex.append('§').append(c);
            m.appendReplacement(out, Matcher.quoteReplacement("§x" + hex));
        }
        m.appendTail(out);
        return out.toString();
    }

    private static String convertShortHex(String s) {
        Matcher m = SHORT_HEX.matcher(s);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            StringBuilder hex = new StringBuilder();
            for (char c : m.group(1).toCharArray()) hex.append('§').append(c);
            m.appendReplacement(out, Matcher.quoteReplacement("§x" + hex));
        }
        m.appendTail(out);
        return out.toString();
    }

    private static String applyGradients(String s) {
        Matcher m = GRADIENT.matcher(s);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            Color start = Color.decode("#" + m.group(1));
            Color end = m.group(2) != null ? Color.decode("#" + m.group(2)) : start;
            String text = m.group(3);
            StringBuilder grad = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                double ratio = text.length() <= 1 ? 0 : (double) i / (text.length() - 1);
                int r = (int) (start.getRed()   + (end.getRed()   - start.getRed())   * ratio);
                int g = (int) (start.getGreen() + (end.getGreen() - start.getGreen()) * ratio);
                int b = (int) (start.getBlue()  + (end.getBlue()  - start.getBlue())  * ratio);
                grad.append(String.format("§x§%x§%x§%x§%x§%x§%x",
                        (r >> 4) & 0xF, r & 0xF,
                        (g >> 4) & 0xF, g & 0xF,
                        (b >> 4) & 0xF, b & 0xF)).append(text.charAt(i));
            }
            m.appendReplacement(out, Matcher.quoteReplacement(grad.toString()));
        }
        m.appendTail(out);
        return out.toString();
    }
}
