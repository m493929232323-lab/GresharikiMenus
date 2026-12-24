package ru.greshariki.menus.action;

import ru.greshariki.menus.utils.Placeholders;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ActionConsole extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), Placeholders.replace(args, player));
        return true;
    }
}
