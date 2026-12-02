package dev.zerek.featherprefix.commands;

import dev.zerek.featherprefix.FeatherPrefix;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.MetadataValue;
import org.jetbrains.annotations.NotNull;

public class PrefixCommand implements CommandExecutor {

    private final FeatherPrefix plugin;

    public PrefixCommand(FeatherPrefix plugin) {
        this.plugin = plugin;
    }

    private boolean isVanished(Player player) {
        for (MetadataValue meta : player.getMetadata("vanished")) {
            if (meta.asBoolean()) return true;
        }
        return false;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player)) {
            displayChart(sender);
            return true;
        }
        Player requester = (Player) sender;

        if (args.length == 0) {
            displayChart(requester);
            displayHours(requester, requester, true);
            return true;
        }

        Player online = plugin.getServer().getPlayerExact(args[0]);
        if (online != null) {
            displayChart(requester);
            displayHours(requester, online, !isVanished(online));
            return true;
        }

        OfflinePlayer offline = plugin.getServer().getOfflinePlayer(args[0]);
        if (!offline.hasPlayedBefore()) {
            requester.sendMessage(ChatColor.of("#E4453A") + "Player not found");
            return true;
        }

        displayChart(requester);
        displayHours(requester, offline, false);
        return true;
    }

    public void displayChart(CommandSender s){
        s.sendMessage(MiniMessage.miniMessage().deserialize("<#656b96>Prefix<gray>: <dark_gray>I  II  III  IV  V    VI    VII   VIII  IX     <dark_red>X    Y     Z"));
        s.sendMessage(MiniMessage.miniMessage().deserialize("<#656b96>Hours<gray>: <#949bd1>1  8  20  45  90  170  320  580  1090  2k   5k   15k"));
    }

    public void displayHours(Player requester, OfflinePlayer p, boolean showMinutes){
        int totalMinutes = p.getStatistic(Statistic.PLAY_ONE_MINUTE)/20/60;
        int hours = totalMinutes / 60;
        String primary = ChatColor.of("#949bd1").toString();
        String secondary = ChatColor.of("#656b96").toString();
        String time = showMinutes
                ? primary + hours + " hour(s) " + (totalMinutes % 60) + " minute(s)"
                : primary + hours + " hour(s) " + secondary + "(offline)";
        requester.sendMessage(primary + p.getName() + secondary + " Time: " + time);
    }
}
