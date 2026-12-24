package ru.greshariki.menus.action;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class ActionSound extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        String[] parts = args.split(" ");
        float volume = parts.length > 1 ? parseFloat(parts[1], 1f) : 1f;
        float pitch = parts.length > 2 ? parseFloat(parts[2], 1f) : 1f;

        Sound sound = null;
        try {
            sound = Registry.SOUNDS.get(NamespacedKey.minecraft(parts[0].toLowerCase()));
        } catch (IllegalArgumentException ignored) {}
        if (sound != null) player.playSound(player.getLocation(), sound, volume, pitch);
        return true;
    }

    private float parseFloat(String s, float def) {
        try { return Float.parseFloat(s); } catch (Exception e) { return def; }
    }
}
