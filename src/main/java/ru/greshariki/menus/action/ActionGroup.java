package ru.greshariki.menus.action;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.node.types.InheritanceNode;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.menu.GMenu;
import ru.greshariki.menus.utils.HexUtil;
import org.bukkit.entity.Player;

public class ActionGroup extends Action {

    @Override public boolean run(GMenu menu, Player player, String args) {
        LuckPerms lp = GMenus.get().hooks().luckPerms();
        if (lp == null) {
            player.sendMessage(HexUtil.color("&cLuckPerms не установлен!"));
            return false;
        }

        // формат: add/remove группа [сообщение об успехе]
        String[] parts = args.split(" ", 3);
        if (parts.length < 2) return false;

        String mode = parts[0].toLowerCase();
        String group = parts[1].toLowerCase();

        boolean[] ok = {false};
        lp.getUserManager().modifyUser(player.getUniqueId(), user -> {
            InheritanceNode node = InheritanceNode.builder(group).build();
            if (mode.equals("add")) {
                user.data().add(node);
                ok[0] = true;
            } else if (mode.equals("remove")) {
                user.data().remove(node);
                ok[0] = true;
            }
        });

        if (!ok[0]) {
            player.sendMessage(HexUtil.color("&cНеизвестный режим: " + mode + " (нужен add или remove)"));
            return false;
        }

        player.sendMessage(HexUtil.color(parts.length > 2 ? parts[2] : "&aГруппа обновлена!"));
        return true;
    }
}
