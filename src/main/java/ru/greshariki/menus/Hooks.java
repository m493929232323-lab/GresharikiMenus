package ru.greshariki.menus;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.milkbowl.vault.economy.Economy;
import org.black_ixx.playerpoints.PlayerPointsAPI;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.ArrayList;
import java.util.List;

public class Hooks {

    private final GMenus plugin;
    private Economy economy;
    private PlayerPointsAPI pointsApi;
    private LuckPerms luckPerms;
    private boolean papi;

    public Hooks(GMenus plugin) { this.plugin = plugin; }

    public void setup() {
        try {
            RegisteredServiceProvider<Economy> eco =
                    plugin.getServer().getServicesManager().getRegistration(Economy.class);
            economy = eco != null ? eco.getProvider() : null;
        } catch (NoClassDefFoundError ex) {
            economy = null;
        }

        try {
            RegisteredServiceProvider<PlayerPointsAPI> pp =
                    plugin.getServer().getServicesManager().getRegistration(PlayerPointsAPI.class);
            pointsApi = pp != null ? pp.getProvider() : null;
        } catch (NoClassDefFoundError ex) {
            pointsApi = null;
        }

        try {
            if (plugin.getServer().getPluginManager().getPlugin("LuckPerms") != null) {
                luckPerms = LuckPermsProvider.get();
            }
        } catch (NoClassDefFoundError | IllegalStateException ex) {
            luckPerms = null;
        }

        papi = plugin.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null;
    }

    public Economy economy() { return economy; }
    public PlayerPointsAPI pointsApi() { return pointsApi; }
    public LuckPerms luckPerms() { return luckPerms; }
    public boolean isPapi() { return papi; }

    public String hookSummary() {
        List<String> out = new ArrayList<>();
        out.add(economy != null ? "Vault: да" : "Vault: нет");
        out.add(pointsApi != null ? "PlayerPoints: да" : "PlayerPoints: нет");
        out.add(luckPerms != null ? "LuckPerms: да" : "LuckPerms: нет");
        out.add(papi ? "PlaceholderAPI: да" : "PlaceholderAPI: нет");
        return String.join(", ", out);
    }
}
