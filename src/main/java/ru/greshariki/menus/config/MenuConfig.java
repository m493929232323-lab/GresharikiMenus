package ru.greshariki.menus.config;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class MenuConfig {

    private final String id, title, openSound, fillName, fillMaterial;
    private final int size, baseDelay, fillAmount;
    private final boolean animation, registerCommand;
    private final String command;
    private final List<MenuItem> items;

    public MenuConfig(String id, String title, int size, String openSound, int baseDelay,
                      boolean animation, List<MenuItem> items,
                      String fillMaterial, String fillName, int fillAmount,
                      boolean registerCommand, String command) {
        this.id = id; this.title = title; this.size = size;
        this.openSound = openSound; this.baseDelay = baseDelay; this.animation = animation;
        this.items = items;
        this.fillMaterial = fillMaterial; this.fillName = fillName; this.fillAmount = fillAmount;
        this.registerCommand = registerCommand; this.command = command;
    }

    public ItemStack buildFillItem() {
        if (fillMaterial == null) return null;
        Material mat = Material.matchMaterial(fillMaterial);
        if (mat == null) return null;
        ItemStack item = new ItemStack(mat, Math.max(1, fillAmount));
        if (fillName != null) {
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(fillName);
            item.setItemMeta(meta);
        }
        return item;
    }

    public String id() { return id; }
    public String title() { return title; }
    public int size() { return Math.max(9, Math.min(size, 54)) / 9 * 9; }
    public String openSound() { return openSound; }
    public int baseDelay() { return baseDelay; }
    public boolean animation() { return animation; }
    public List<MenuItem> items() { return items; }
    public boolean registerCommand() { return registerCommand; }
    public String command() { return command; }

    public static MenuConfig parse(String id, ConfigurationSection ms) {
        List<MenuItem> items = new ArrayList<>();
        ConfigurationSection is = ms.getConfigurationSection("items");
        if (is != null) {
            for (String key : is.getKeys(false)) {
                ConfigurationSection itemSec = is.getConfigurationSection(key);
                if (itemSec != null) items.add(MenuItem.parse(itemSec));
            }
        }

        String fillMaterial = null, fillName = null;
        int fillAmount = 1;
        if (ms.isConfigurationSection("fill_item")) {
            ConfigurationSection fs = ms.getConfigurationSection("fill_item");
            fillMaterial = fs.getString("material");
            fillName = fs.getString("name");
            fillAmount = fs.getInt("amount", 1);
        }

        return new MenuConfig(id,
                ms.getString("title", "&8Меню"),
                ms.getInt("size", 27),
                ms.getString("open_sound", "ITEM_BOOK_PAGE_TURN"),
                ms.getInt("base_delay", 10),
                ms.getBoolean("animation", true),
                items, fillMaterial, fillName, fillAmount,
                ms.getBoolean("register_command", false),
                ms.getString("command", null));
    }
}
