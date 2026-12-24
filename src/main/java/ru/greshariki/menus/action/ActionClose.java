package ru.greshariki.menus.action;

import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public class ActionClose extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        player.closeInventory();
        return true;
    }
}
