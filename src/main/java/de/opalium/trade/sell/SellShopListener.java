package de.opalium.trade.sell;

import de.opalium.trade.OpaliumTradePlugin;
import de.opalium.trade.util.MessageUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class SellShopListener implements Listener {

    private final OpaliumTradePlugin plugin;
    private final SellShopService service;
    private final SellShopGui gui;

    public SellShopListener(OpaliumTradePlugin plugin, SellShopService service, SellShopGui gui) {
        this.plugin = plugin;
        this.service = service;
        this.gui = gui;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!gui.isSellInventory(holder)) {
            return;
        }

        event.setCancelled(true);

        Player player = (Player) event.getWhoClicked();
        if (!player.hasPermission("opalium.sellshop.use")) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_permission", "")));
            player.closeInventory();
            return;
        }

        if (!service.isReady()) {
            player.sendMessage(MessageUtil.color("&cSell-Shop kann nicht genutzt werden. EssentialsX/Vault fehlen."));
            player.closeInventory();
            return;
        }

        int rawSlot = event.getRawSlot();
        Inventory inventory = event.getInventory();

        if (rawSlot < 27) {
            handleButtonClick(player, rawSlot, inventory);
            return;
        }

        if (rawSlot >= 27 && rawSlot <= 53) {
            int playerSlot = 9 + (rawSlot - 27);
            ItemStack stack = player.getInventory().getItem(playerSlot);
            attemptSellSingle(player, stack, playerSlot, inventory);
        } else {
            int playerSlot = event.getSlot();
            ItemStack stack = event.getCurrentItem();
            attemptSellSingle(player, stack, playerSlot, inventory);
        }
    }

    private void handleButtonClick(Player player, int slot, Inventory inventory) {
        switch (slot) {
            case 12 -> sellHand(player, inventory);
            case 14 -> sellAll(player, inventory);
            case 16 -> player.closeInventory();
            default -> {
            }
        }
    }

    private void sellHand(Player player, Inventory inventory) {
        if (!player.hasPermission("opalium.sellshop.sell") || !player.hasPermission("opalium.sellshop.sell.hand")) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_permission", "")));
            return;
        }

        ItemStack hand = player.getInventory().getItemInMainHand();
        SellTransactionResult result = service.sellStack(player, hand);
        if (!result.hasWorth()) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_worth", "")));
            return;
        }

        player.getInventory().setItemInMainHand(null);
        gui.refreshPlayerItems(player, inventory);
    }

    private void sellAll(Player player, Inventory inventory) {
        if (!player.hasPermission("opalium.sellshop.sell") || !player.hasPermission("opalium.sellshop.sell.all")) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_permission", "")));
            return;
        }

        SellTransactionResult result = service.sellAll(player);
        if (result.getAmount() <= 0) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_worth", "")));
            return;
        }

        String msg = plugin.getConfig().getString("sellshop.messages.sold_all", "");
        msg = MessageUtil.replace(msg, "%total_items%", String.valueOf(result.getAmount()));
        msg = MessageUtil.replace(msg, "%total_price%", String.valueOf(result.getPrice()));
        player.sendMessage(MessageUtil.color(msg));

        gui.refreshPlayerItems(player, inventory);
    }

    private void attemptSellSingle(Player player, ItemStack stack, int playerSlot, Inventory inventory) {
        if (!player.hasPermission("opalium.sellshop.sell")) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_permission", "")));
            return;
        }

        SellTransactionResult result = service.sellStack(player, stack);
        if (!result.hasWorth()) {
            player.sendMessage(MessageUtil.color(plugin.getConfig().getString("sellshop.messages.no_worth", "")));
            return;
        }

        player.getInventory().setItem(playerSlot, null);
        gui.refreshPlayerItems(player, inventory);
    }
}
