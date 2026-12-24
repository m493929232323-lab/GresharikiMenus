package ru.greshariki.menus.menu;

import org.bukkit.entity.Player;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.config.MenuConfig;
import ru.greshariki.menus.utils.HexUtil;

public class MenuManager {

    private final GMenus plugin;

    public MenuManager(GMenus plugin) { this.plugin = plugin; }

    public void open(Player player, String id, int page) {
        MenuConfig config = plugin.getConfigManager().getMenu(id);
        if (config == null) {
            player.sendMessage(HexUtil.color("&cМеню '" + id + "' не найдено!"));
            return;
        }
        GMenu menu = new GMenu(plugin, config, player);
        menu.open();
        if (page > 1) menu.openPage(page);
    }
}
