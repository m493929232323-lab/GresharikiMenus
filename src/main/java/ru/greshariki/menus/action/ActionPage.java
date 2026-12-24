package ru.greshariki.menus.action;

import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public class ActionPage extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        try {
            menu.openPage(Integer.parseInt(args.trim()));
        } catch (NumberFormatException ignored) {}
        return true;
    }
}
