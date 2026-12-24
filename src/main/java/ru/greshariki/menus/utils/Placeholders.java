package ru.greshariki.menus.utils;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.greshariki.menus.GMenus;

public final class Placeholders {

    private Placeholders() {}

    public static String replace(String input, Player player) {
        if (input == null) return null;
        String s = input
                .replace("%player%", player.getName())
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()))
                .replace("%version%", GMenus.get().getDescription().getVersion());

        if (GMenus.get().hooks().isPapi()) {
            s = me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, s);
        }
        return s;
    }
}
