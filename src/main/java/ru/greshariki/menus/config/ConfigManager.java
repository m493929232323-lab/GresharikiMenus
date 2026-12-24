package ru.greshariki.menus.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.greshariki.menus.GMenus;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {

    private final GMenus plugin;
    private final Map<String, MenuConfig> menus = new HashMap<>();

    public ConfigManager(GMenus plugin) { this.plugin = plugin; }

    /** Загружает все меню из plugins/GresharikiMenus/menus/*.yml (формат DeluxeMenus: gui_menus). */
    public void loadMenus() {
        menus.clear();

        File folder = new File(plugin.getDataFolder(), "menus");
        if (!folder.exists()) folder.mkdirs();

        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".yml"));
        if (files == null || files.length == 0) {
            plugin.getLogger().warning("В папке menus нет ни одного меню!");
            return;
        }

        for (File file : files) {
            try {
                YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
                ConfigurationSection root = yml.getConfigurationSection("gui_menus");
                if (root == null) {
                    plugin.getLogger().warning("В файле " + file.getName() + " нет секции gui_menus!");
                    continue;
                }
                for (String id : root.getKeys(false)) {
                    ConfigurationSection sec = root.getConfigurationSection(id);
                    if (sec != null) menus.put(id.toLowerCase(), MenuConfig.parse(id, sec));
                }
            } catch (Exception ex) {
                plugin.getLogger().warning("Ошибка чтения " + file.getName() + ": " + ex.getMessage());
            }
        }

        plugin.getLogger().info("Загружено меню: " + menus.size());
    }

    public MenuConfig getMenu(String id) { return menus.get(id.toLowerCase()); }

    public List<String> getMenuIds() { return new ArrayList<>(menus.keySet()); }

    public int menuCount() { return menus.size(); }
}
