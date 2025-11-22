package de.opalium.trade.auction;

import de.opalium.trade.OpaliumTradePlugin;
import de.opalium.trade.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class AuctionCommand implements CommandExecutor {

    private final OpaliumTradePlugin plugin;
    private final AuctionGui gui;

    public AuctionCommand(OpaliumTradePlugin plugin, AuctionGui gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (!plugin.getConfig().getBoolean("auction.enabled", true)) {
            player.sendMessage(MessageUtil.color("&cDas Auktionshaus ist deaktiviert."));
            return true;
        }

        if (!player.hasPermission("opalium.auction.use")) {
            player.sendMessage(MessageUtil.color("&cDafür hast du keine Berechtigung."));
            return true;
        }

        gui.open(player, 0);
        return true;
    }
}
