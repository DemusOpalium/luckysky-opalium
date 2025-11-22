package de.opalium.trade.sell;

import de.opalium.trade.OpaliumTradePlugin;
import de.opalium.trade.util.MessageUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.UUID;

public class SellShopGui {

    private static final int GUI_SIZE = 54;
    private final OpaliumTradePlugin plugin;
    private final SellShopService service;

    public SellShopGui(OpaliumTradePlugin plugin, SellShopService service) {
        this.plugin = plugin;
        this.service = service;
    }

    public void open(Player player) {
        String title = plugin.getConfig().getString("sellshop.gui-title", "Sell-Shop");
        Inventory inventory = Bukkit.createInventory(new SellShopHolder(player.getUniqueId()), GUI_SIZE, MessageUtil.color(title));

        decorate(inventory);
        populateButtons(inventory);
        populatePlayerItems(player, inventory);

        player.openInventory(inventory);
    }

    private void decorate(Inventory inventory) {
        ItemStack filler = createNamedItem(Material.SCULK_VEIN, " &8");
        for (int slot = 0; slot < 9; slot++) {
            inventory.setItem(slot, filler);
        }
    }

    private void populateButtons(Inventory inventory) {
        inventory.setItem(10, createNamedItem(Material.BOOK, "&eInformationen"));
        inventory.setItem(12, createNamedItem(Material.HOPPER, "&eSell-Hand"));
        inventory.setItem(14, createNamedItem(Material.CHEST_MINECART, "&eSell-All"));
        inventory.setItem(16, createNamedItem(Material.BARRIER, "&cZurück"));
    }

    private void populatePlayerItems(Player player, Inventory inventory) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < 27; i++) {
            int playerSlot = i + 9; // skip hotbar slots in the mirrored area
            if (playerSlot >= contents.length) {
                break;
            }
            ItemStack clone = contents[playerSlot] == null ? null : contents[playerSlot].clone();
            inventory.setItem(27 + i, clone);
        }
    }

    public void refreshPlayerItems(Player player, Inventory inventory) {
        populatePlayerItems(player, inventory);
    }

    private ItemStack createNamedItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(MessageUtil.color(name));
            meta.addItemFlags(ItemFlag.values());
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isSellInventory(InventoryHolder holder) {
        return holder instanceof SellShopHolder;
    }

    public UUID getInventoryOwner(InventoryHolder holder) {
        if (holder instanceof SellShopHolder sellHolder) {
            return sellHolder.getPlayerId();
        }
        return null;
    }

    private static class SellShopHolder implements InventoryHolder {
        private final UUID playerId;

        private SellShopHolder(UUID playerId) {
            this.playerId = playerId;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }

        public UUID getPlayerId() {
            return playerId;
        }
    }
}
