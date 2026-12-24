package ru.greshariki.menus.action;

import ru.greshariki.menus.utils.HexUtil;
import ru.greshariki.menus.utils.Placeholders;
import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public class ActionMessage extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        player.sendMessage(HexUtil.color(Placeholders.replace(args, player)));
        return true;
    }
}
