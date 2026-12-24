package ru.greshariki.menus.menu;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import ru.greshariki.menus.GMenus;

public class Requirement {

    public enum Type { PERMISSION, HAS_MONEY, HAS_POINTS, HAS_ITEM, ALWAYS }

    private final Type type;
    private final String permission;
    private final int amount;
    private final Material material;

    public Requirement(Type type, String permission, int amount, Material material) {
        this.type = type;
        this.permission = permission;
        this.amount = amount;
        this.material = material;
    }

    public boolean check(Player player) {
        return switch (type) {
            case ALWAYS -> true;
            case PERMISSION -> permission == null || player.hasPermission(permission);
            case HAS_MONEY -> {
                net.milkbowl.vault.economy.Economy eco = GMenus.get().hooks().economy();
                yield eco != null && eco.getBalance(player) >= amount;
            }
            case HAS_POINTS -> {
                var api = GMenus.get().hooks().pointsApi();
                yield api != null && api.look(player.getUniqueId()) >= amount;
            }
            case HAS_ITEM -> {
                int count = 0;
                for (org.bukkit.inventory.ItemStack i : player.getInventory().getContents())
                    if (i != null && i.getType() == material) count += i.getAmount();
                yield count >= amount;
            }
        };
    }

    public static Requirement parse(ConfigurationSection sec) {
        String raw = sec.getString("type", "always").toUpperCase().replace("-", "_");
        Type type;
        try { type = Type.valueOf(raw); }
        catch (IllegalArgumentException e) { type = Type.ALWAYS; }
        return new Requirement(type,
                sec.getString("permission", null),
                sec.getInt("amount", 1),
                Material.matchMaterial(sec.getString("material", "STONE")));
    }
}
