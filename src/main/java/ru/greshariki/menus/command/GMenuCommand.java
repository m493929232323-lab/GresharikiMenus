package ru.greshariki.menus.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.greshariki.menus.GMenus;
import ru.greshariki.menus.utils.HexUtil;

import java.util.ArrayList;
import java.util.List;

public class GMenuCommand implements CommandExecutor, TabCompleter {

    private final GMenus plugin;

    public GMenuCommand(GMenus plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(HexUtil.color("&aGresharikiMenus &7v" + plugin.getDescription().getVersion()
                    + " &8— " + plugin.hooks().hookSummary()));
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("gmenus.reload")) return true;
            plugin.reload();
            sender.sendMessage(HexUtil.color("&aКонфиг и меню перезагружены."));
            return true;
        }
        if (args[0].equalsIgnoreCase("open") && sender instanceof Player player) {
            if (args.length < 2) {
                player.sendMessage(HexUtil.color("&cИспользование: /gmenu open <id> [страница]"));
                return true;
            }
            int page = 1;
            if (args.length > 2) try { page = Integer.parseInt(args[2]); } catch (NumberFormatException ignored) {}
            plugin.getMenuManager().open(player, args[1], page);
            return true;
        }
        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(HexUtil.color("&aМеню: &f" + String.join(", ", plugin.getConfigManager().getMenuIds())));
            return true;
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("open"); out.add("list"); out.add("reload");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("open")) {
            out.addAll(plugin.getConfigManager().getMenuIds());
        }
        return out;
    }
}
