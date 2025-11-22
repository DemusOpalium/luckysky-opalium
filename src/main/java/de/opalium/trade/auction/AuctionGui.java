package de.opalium.trade.auction;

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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class AuctionGui {

    private static final int GUI_SIZE = 54;
    private final AuctionService service;
    private final OpaliumTradePlugin plugin;

    public AuctionGui(OpaliumTradePlugin plugin, AuctionService service) {
        this.plugin = plugin;
        this.service = service;
    }

    public void open(Player player, int page) {
        String title = plugin.getConfig().getString("auction.gui-title", "Auktionshaus");
        Inventory inventory = Bukkit.createInventory(new AuctionHolder(player.getUniqueId(), page), GUI_SIZE, MessageUtil.color(title + " §7| Seite " + (page + 1)));

        decorate(inventory);
        populateListings(inventory, page);
        populateNavigation(inventory, page);

        player.openInventory(inventory);
    }

    private void decorate(Inventory inventory) {
        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " &8");
        for (int slot = 0; slot < 9; slot++) {
            inventory.setItem(slot, filler);
        }
    }

    private void populateListings(Inventory inventory, int page) {
        List<AuctionListing> listings = service.getListings();
        int start = page * 28;
        int end = Math.min(listings.size(), start + 28);
        int invSlot = 9;

        for (int i = start; i < end && invSlot < 37; i++) {
            AuctionListing listing = listings.get(i);
            ItemStack display = listing.getItem().clone();
            ItemMeta meta = display.getItemMeta();
            if (meta != null) {
                List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
                lore.add(MessageUtil.color("&7Preis: &e" + listing.getPrice()));
                lore.add(MessageUtil.color("&7Verkäufer: &f" + listing.getSeller()));
                lore.add(MessageUtil.color("&7Erstellt: &f" + new SimpleDateFormat("dd.MM.yyyy HH:mm").format(new Date(listing.getCreatedAt()))));
                lore.add(MessageUtil.color("&8Klicke zum Kaufen (noch nicht implementiert)"));
                meta.setLore(lore);
                meta.addItemFlags(ItemFlag.values());
                display.setItemMeta(meta);
            }
            inventory.setItem(invSlot, display);
            invSlot++;
            if (invSlot % 9 == 0) {
                invSlot += 2; // skip navigation columns
            }
        }
    }

    private void populateNavigation(Inventory inventory, int page) {
        String prevName = plugin.getConfig().getString("auction.navigation.previous-name", "&e<< Zurück");
        String nextName = plugin.getConfig().getString("auction.navigation.next-name", "&eWeiter >>");
        String closeName = plugin.getConfig().getString("auction.navigation.close-name", "&cSchließen");

        inventory.setItem(45, createItem(Material.ARROW, prevName));
        inventory.setItem(49, createItem(Material.BARRIER, closeName));
        inventory.setItem(53, createItem(Material.ARROW, nextName));
    }

    private ItemStack createItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(MessageUtil.color(name));
            meta.addItemFlags(ItemFlag.values());
            item.setItemMeta(meta);
        }
        return item;
    }

    public boolean isAuctionInventory(InventoryHolder holder) {
        return holder instanceof AuctionHolder;
    }

    public UUID getOwner(InventoryHolder holder) {
        if (holder instanceof AuctionHolder auctionHolder) {
            return auctionHolder.playerId;
        }
        return null;
    }

    public int getPage(InventoryHolder holder) {
        if (holder instanceof AuctionHolder auctionHolder) {
            return auctionHolder.page;
        }
        return 0;
    }

    private static class AuctionHolder implements InventoryHolder {
        private final UUID playerId;
        private final int page;

        private AuctionHolder(UUID playerId, int page) {
            this.playerId = playerId;
            this.page = page;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
