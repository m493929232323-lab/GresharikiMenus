package ru.greshariki.menus.config;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.greshariki.menus.menu.GMenu;
import ru.greshariki.menus.menu.Requirement;
import ru.greshariki.menus.utils.HexUtil;
import ru.greshariki.menus.utils.Placeholders;

import java.util.ArrayList;
import java.util.List;

public class MenuItem {

    private final List<Integer> slots;
    private final int page;
    private final Material material;
    private final int amount;
    private final String name;
    private final List<String> lore;
    private final List<String> enchantments;
    private final boolean unbreakable;
    private final boolean hideAttributes;

    private final int delay;              // задержка появления (тики) — наша фича
    private final String placeSound;      // звук при появлении — наша фича
    private final int priority;           // как у DeluxeMenus: меньше = главнее

    private final List<String> actions;
    private final Requirement viewRequirement;
    private final Requirement clickRequirement;
    private final List<String> denyActions;

    public MenuItem(List<Integer> slots, int page, Material material, int amount,
                    String name, List<String> lore, List<String> enchantments,
                    boolean unbreakable, boolean hideAttributes,
                    int delay, String placeSound, int priority,
                    List<String> actions, Requirement viewRequirement,
                    Requirement clickRequirement, List<String> denyActions) {
        this.slots = slots;
        this.page = page;
        this.material = material;
        this.amount = amount;
        this.name = name;
        this.lore = lore;
        this.enchantments = enchantments;
        this.unbreakable = unbreakable;
        this.hideAttributes = hideAttributes;
        this.delay = delay;
        this.placeSound = placeSound;
        this.priority = priority;
        this.actions = actions;
        this.viewRequirement = viewRequirement;
        this.clickRequirement = clickRequirement;
        this.denyActions = denyActions;
    }

    public ItemStack build(Player player) {
        ItemStack item = new ItemStack(material, Math.max(1, amount));
        ItemMeta meta = item.getItemMeta();

        if (name != null) meta.setDisplayName(HexUtil.color(Placeholders.replace(name, player)));

        if (lore != null && !lore.isEmpty()) {
            List<String> out = new ArrayList<>();
            for (String line : lore) out.add(HexUtil.color(Placeholders.replace(line, player)));
            meta.setLore(out);
        }

        for (String e : enchantments) {
            String[] parts = e.split(":");
            Enchantment ench = null;
            try {
                ench = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(parts[0].toLowerCase()));
            } catch (IllegalArgumentException ignored) {}
            if (ench != null && parts.length > 1) {
                try { meta.addEnchant(ench, Integer.parseInt(parts[1]), true); } catch (Exception ignored) {}
            }
        }

        if (unbreakable) meta.setUnbreakable(true);
        if (hideAttributes) meta.addItemFlags(ItemFlag.values());

        item.setItemMeta(meta);
        return item;
    }

    public List<Integer> slots() { return slots; }
    public int page() { return page; }
    public int delay() { return delay; }
    public String placeSound() { return placeSound; }
    public int priority() { return priority; }
    public List<String> actions() { return actions; }
    public Requirement viewRequirement() { return viewRequirement; }
    public Requirement clickRequirement() { return clickRequirement; }

    /** Клик: сначала click_requirement, потом цепочка действий. */
    public void click(GMenu menu, Player player) {
        if (clickRequirement != null && !clickRequirement.check(player)) {
            if (denyActions != null) ru.greshariki.menus.action.Actions.runChain(menu, player, denyActions);
            return;
        }
        ru.greshariki.menus.action.Actions.runChain(menu, player, actions);
    }

    public static MenuItem parse(ConfigurationSection sec) {
        List<Integer> slots = parseSlots(sec.getString("slot", "0"));
        int page = sec.getInt("page", 1);

        Material mat = Material.matchMaterial(sec.getString("material", "STONE"));
        if (mat == null) mat = Material.STONE;

        List<String> lore = sec.getStringList("lore");
        List<String> enchantments = sec.getStringList("enchantments");
        List<String> actions = sec.getStringList("actions");
        List<String> denyActions = sec.getStringList("deny_actions");

        Requirement view = null;
        if (sec.isConfigurationSection("view_requirement"))
            view = Requirement.parse(sec.getConfigurationSection("view_requirement"));

        Requirement click = null;
        if (sec.isConfigurationSection("click_requirement"))
            click = Requirement.parse(sec.getConfigurationSection("click_requirement"));

        return new MenuItem(slots, page, mat, sec.getInt("amount", 1),
                sec.getString("name", null), lore, enchantments,
                sec.getBoolean("unbreakable", false),
                sec.getBoolean("hide_attributes", false),
                sec.getInt("delay", 0),
                sec.getString("place_sound", null),
                sec.getInt("priority", 0),
                actions, view, click, denyActions);
    }

    /** Поддержка "0-8,12,18-26" — как у DeluxeMenus. */
    private static List<Integer> parseSlots(String raw) {
        List<Integer> slots = new ArrayList<>();
        for (String part : raw.split(",")) {
            part = part.trim();
            if (part.contains("-")) {
                String[] range = part.split("-", 2);
                try {
                    int from = Integer.parseInt(range[0].trim());
                    int to = Integer.parseInt(range[1].trim());
                    for (int i = from; i <= to; i++) slots.add(i);
                } catch (NumberFormatException ignored) {}
            } else {
                try { slots.add(Integer.parseInt(part)); } catch (NumberFormatException ignored) {}
            }
        }
        return slots;
    }
}
