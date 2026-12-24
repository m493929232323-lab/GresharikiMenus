package ru.greshariki.menus.menu;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.config.MenuItem;

public class MenuListener implements Listener {

    private final GMenus plugin;

    public MenuListener(GMenus plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        Inventory top = e.getView().getTopInventory();
        if (!(top.getHolder() instanceof GMenu menu)) return;

        if (e.getClickedInventory() == top) {
            e.setCancelled(true);
            if (!(e.getWhoClicked() instanceof Player player)) return;

            MenuItem item = menu.itemAt(e.getRawSlot());
            if (item != null) item.click(menu, player);
        } else if (e.getClick().isShiftClick()
                || e.getClick() == org.bukkit.event.inventory.ClickType.NUMBER_KEY
                || e.getClick() == org.bukkit.event.inventory.ClickType.SWAP_OFFHAND) {
            // шифт-клик и хоткеи из нижнего инвентаря не должны двигать предметы
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof GMenu) e.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof GMenu menu) menu.cancelTasks();
    }
}
