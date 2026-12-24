package ru.greshariki.menus;

import ru.greshariki.menus.command.GMenuCommand;
import ru.greshariki.menus.config.ConfigManager;
import ru.greshariki.menus.menu.MenuListener;
import ru.greshariki.menus.menu.MenuManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class GMenus extends JavaPlugin {

    private static GMenus instance;

    private Hooks hooks;
    private ConfigManager configManager;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        hooks = new Hooks(this);
        hooks.setup();

        saveMenusFolder();

        configManager = new ConfigManager(this);
        configManager.loadMenus();

        menuManager = new MenuManager(this);

        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        GMenuCommand cmd = new GMenuCommand(this);
        getCommand("gmenu").setExecutor(cmd);
        getCommand("gmenu").setTabCompleter(cmd);

        getLogger().info("GresharikiMenus v" + getDescription().getVersion()
                + " загружено: " + configManager.menuCount() + " меню. Хуки: "
                + hooks.hookSummary());
    }

    private void saveMenusFolder() {
        File folder = new File(getDataFolder(), "menus");
        if (!folder.exists()) folder.mkdirs();
        File mainMenu = new File(folder, "main.yml");
        if (!mainMenu.exists()) {
            try {
                saveResource("menus/main.yml", false);
            } catch (IllegalArgumentException ex) {
                getLogger().warning("menus/main.yml не найден в jar");
            }
        }
    }

    public void reload() {
        reloadConfig();
        configManager.loadMenus();
    }

    public static GMenus get() { return instance; }
    public Hooks hooks() { return hooks; }
    public ConfigManager getConfigManager() { return configManager; }
    public MenuManager getMenuManager() { return menuManager; }
}
