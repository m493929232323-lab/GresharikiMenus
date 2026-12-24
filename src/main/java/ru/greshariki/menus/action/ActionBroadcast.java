package ru.greshariki.menus.action;

import ru.greshariki.menus.utils.HexUtil;
import ru.greshariki.menus.utils.Placeholders;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class ActionBroadcast extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        Bukkit.broadcastMessage(HexUtil.color(Placeholders.replace(args, player)));
        return true;
    }
}
