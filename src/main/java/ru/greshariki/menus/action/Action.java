package ru.greshariki.menus.action;

import ru.greshariki.menus.menu.GMenu;
import org.bukkit.entity.Player;

public abstract class Action {
    /** @return false — прервать цепочку (как [buy] при нехватке средств). */
    public abstract boolean run(GMenu menu, Player player, String args);
}
