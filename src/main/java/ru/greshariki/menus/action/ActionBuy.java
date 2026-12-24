package ru.greshariki.menus.action;

import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.menu.GMenu;
import ru.greshariki.menus.utils.HexUtil;
import org.bukkit.entity.Player;

public class ActionBuy extends Action {
    @Override public boolean run(GMenu menu, Player player, String args) {
        String[] parts = args.split(" ", 2);
        String[] kv = parts[0].split(":");
        String currency = kv.length > 1 ? kv[0] : "money";
        int amount;
        try { amount = Integer.parseInt(kv.length > 1 ? kv[1] : parts[0]); }
        catch (NumberFormatException e) { return false; }

        var hooks = GMenus.get().hooks();
        boolean ok;
        if (currency.equalsIgnoreCase("points")) {
            PlayerPointsAPI api = hooks.pointsApi();
            ok = api != null && api.look(player.getUniqueId()) >= amount;
            if (ok) ok = api.take(player.getUniqueId(), amount);
        } else {
            Economy eco = hooks.economy();
            ok = eco != null && eco.getBalance(player) >= amount;
            if (ok) ok = eco.withdrawPlayer(player, amount).transactionSuccess();
        }

        if (!ok) player.sendMessage(HexUtil.color(
                parts.length > 1 ? parts[1] : "&cНедостаточно средств!"));
        return ok;
    }
}
