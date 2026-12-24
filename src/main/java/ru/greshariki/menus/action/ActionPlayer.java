package ru.greshariki.menus.action;

import ru.greshariki.menus.utils.Placeholders;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public class ActionPlayer extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        player.performCommand(Placeholders.replace(args, player));
        return true;
    }
}
