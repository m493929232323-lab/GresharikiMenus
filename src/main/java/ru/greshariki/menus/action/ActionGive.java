package ru.greshariki.menus.action;

import ru.greshariki.menus.menu.GMenu;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ActionGive extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        String[] parts = args.split(" ");
        Material mat = Material.matchMaterial(parts[0]);
        int amount = parts.length > 1 ? parseInt(parts[1]) : 1;
        if (mat != null) player.getInventory().addItem(new ItemStack(mat, amount));
        return true;
    }
    private int parseInt(String s) { try { return Integer.parseInt(s); } catch (Exception e) { return 1; } }
}
