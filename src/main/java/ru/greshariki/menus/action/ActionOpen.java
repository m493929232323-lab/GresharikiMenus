package ru.greshariki.menus.action;

import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public class ActionOpen extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        GMenus.get().getMenuManager().open(player, args.toLowerCase(), 1);
        return true;
    }
}
