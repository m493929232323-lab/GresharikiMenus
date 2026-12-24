package ru.greshariki.menus.action;

import org.bukkit.entity.Player;
import ru.greshariki.menus.menu.GMenu;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Actions {

    private Actions() {}

    private static final Pattern PATTERN = Pattern.compile("\\[([a-zA-Z]+)]\\s*(.*)");

    public static Action parse(String raw) {
        if (raw == null) return null;
        Matcher m = PATTERN.matcher(raw.trim());
        if (!m.find()) return null;
        String prefix = m.group(1).toLowerCase();
        return switch (prefix) {
            case "message", "msg" -> new ActionMessage();
            case "player", "command" -> new ActionPlayer();
            case "console" -> new ActionConsole();
            case "broadcast" -> new ActionBroadcast();
            case "open" -> new ActionOpen();
            case "close" -> new ActionClose();
            case "sound" -> new ActionSound();
            case "buy" -> new ActionBuy();
            case "give" -> new ActionGive();
            case "page" -> new ActionPage();
            case "group", "luckperms" -> new ActionGroup();
            default -> null;
        };
    }

    /** Выполняет список экшенов по порядку; [buy] и [group] могут остановить цепочку. */
    public static void runChain(GMenu menu, Player player, List<String> rawActions) {
        for (String raw : rawActions) {
            Action action = parse(raw);
            if (action == null) continue;
            Matcher m = PATTERN.matcher(raw.trim());
            m.find();
            if (!action.run(menu, player, m.group(2).trim())) break;
        }
    }
}
