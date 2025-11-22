package de.opalium.trade.auction;

import de.opalium.trade.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class AuctionListener implements Listener {

    private final AuctionGui gui;

    public AuctionListener(AuctionGui gui, OpaliumTradePlugin plugin) {
        this.gui = gui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!gui.isAuctionInventory(holder)) {
            return;
        }

        event.setCancelled(true);
        Player player = (Player) event.getWhoClicked();
        if (!player.hasPermission("opalium.auction.use")) {
            player.sendMessage(MessageUtil.color("&cDafür hast du keine Berechtigung."));
            player.closeInventory();
            return;
        }

        int rawSlot = event.getRawSlot();
        int page = gui.getPage(holder);

        if (rawSlot == 45 && page > 0) {
            gui.open(player, page - 1);
        } else if (rawSlot == 53) {
            gui.open(player, page + 1);
        } else if (rawSlot == 49) {
            player.closeInventory();
        } else if (rawSlot >= 9 && rawSlot < 37) {
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null) {
                return;
            }
            player.sendMessage(MessageUtil.color("&eDies ist eine Platzhalter-Version. Kauf-Logik folgt."));
        }
    }
}
