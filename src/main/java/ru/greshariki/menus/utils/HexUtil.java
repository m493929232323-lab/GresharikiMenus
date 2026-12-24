package ru.greshariki.menus.menu;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.config.MenuConfig;
import ru.greshariki.menus.config.MenuItem;
import ru.greshariki.menus.utils.HexUtil;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GMenu implements InventoryHolder {

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacySection();

    private final GMenus plugin;
    private final MenuConfig config;
    private final Player player;
    private Inventory inv;
    private int page = 1;
    private final List<Integer> tasks = new ArrayList<>();

    public GMenu(GMenus plugin, MenuConfig config, Player player) {
        this.plugin = plugin;
        this.config = config;
        this.player = player;
    }

    /** Любое имя звука (enum или ключ с точками) → корректный Sound. */
    private Sound sound(String name) {
        try {
            return Sound.valueOf(name.toUpperCase().replace('.', '_'));
        } catch (IllegalArgumentException e) {
            return Sound.UI_BUTTON_CLICK;
        }
    }

    /** Открытие: звук страницы → пауза → предметы появляются по волне. */
    public void open() {
        inv = Bukkit.createInventory(this, config.size(),
                LEGACY.deserialize(HexUtil.color(config.title())));
        player.openInventory(inv);

        if (!config.animation()) {
            render(true);
            return;
        }

        if (config.openSound() != null)
            player.playSound(player.getLocation(), sound(config.openSound()), 1f, 1f);

        long base = config.baseDelay();
        // базовая отрисовка: всё, у чего delay == 0
        tasks.add(Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!isViewing()) return;
            render(false);
        }, base).getTaskId());

        // предметы с задержкой появляются по одному
        for (MenuItem item : config.items()) {
            if (item.delay() <= 0) continue;
            tasks.add(Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!isViewing()) return;
                if (item.page() != page) return;
                if (item.viewRequirement() != null && !item.viewRequirement().check(player)) return;
                for (int slot : item.slots())
                    if (slot >= 0 && slot < inv.getSize()) inv.setItem(slot, item.build(player));
                if (item.placeSound() != null)
                    player.playSound(player.getLocation(), sound(item.placeSound()), 1f, 1.5f);
            }, base + item.delay()).getTaskId());
        }
    }

    /** Полная отрисовка текущей страницы. */
    public void render(boolean instant) {
        inv.clear();

        // заполнение пустых слотов
        var fill = config.buildFillItem();
        if (fill != null) {
            for (int i = 0; i < inv.getSize(); i++) inv.setItem(i, fill.clone());
        }

        List<MenuItem> items = new ArrayList<>(config.items());
        items.sort(Comparator.comparingInt(MenuItem::priority));

        for (MenuItem item : items) {
            if (item.page() != page) continue;
            if (!instant && item.delay() > 0) continue; // появится позже по анимации
            if (item.viewRequirement() != null && !item.viewRequirement().check(player)) continue;
            for (int slot : item.slots())
                if (slot >= 0 && slot < inv.getSize()) inv.setItem(slot, item.build(player));
        }
    }

    /** Смена страницы (экшен [page]). */
    public void openPage(int newPage) {
        if (newPage < 1) newPage = 1;
        page = newPage;
        render(true);
        if (config.openSound() != null)
            player.playSound(player.getLocation(), sound(config.openSound()), 1f, 1.2f);
    }

    /** Какой предмет сейчас на слоте (с учётом приоритета и требования). */
    public MenuItem itemAt(int slot) {
        MenuItem found = null;
        for (MenuItem item : config.items()) {
            if (item.page() != page || !item.slots().contains(slot)) continue;
            if (item.viewRequirement() != null && !item.viewRequirement().check(player)) continue;
            if (found == null || item.priority() < found.priority()) found = item;
        }
        return found;
    }

    private boolean isViewing() {
        return player.isOnline() && player.getOpenInventory().getTopInventory() == inv;
    }

    public void cancelTasks() {
        for (int id : tasks) Bukkit.getScheduler().cancelTask(id);
        tasks.clear();
    }

    public int page() { return page; }
    public MenuConfig config() { return config; }
    public GMenus plugin() { return plugin; }

    @Override public Inventory getInventory() { return inv; }
}
