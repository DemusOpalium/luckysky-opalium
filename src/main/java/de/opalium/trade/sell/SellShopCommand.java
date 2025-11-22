package de.opalium.trade.sell;

import de.opalium.trade.OpaliumTradePlugin;
import de.opalium.trade.util.MessageUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SellShopCommand implements CommandExecutor {

    private final OpaliumTradePlugin plugin;
    private final SellShopGui gui;

    public SellShopCommand(OpaliumTradePlugin plugin, SellShopGui gui) {
        this.plugin = plugin;
        this.gui = gui;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (!plugin.getConfig().getBoolean("sellshop.enabled", true)) {
            sender.sendMessage(MessageUtil.color("&cDer Sell-Shop ist aktuell deaktiviert."));
            return true;
        }

        if (!player.hasPermission("opalium.sellshop.use")) {
            sender.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_permission", "")));
            return true;
        }

        if (!plugin.getSellShopService().isReady()) {
            sender.sendMessage(MessageUtil.color("&cSell-Shop ist nicht vollständig initialisiert (EssentialsX/Vault fehlen)."));
            return true;
        }

        gui.open(player);
        return true;
    }
}
