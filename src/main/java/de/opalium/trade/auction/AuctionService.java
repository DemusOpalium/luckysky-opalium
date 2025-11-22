package de.opalium.trade.auction;

import de.opalium.trade.OpaliumTradePlugin;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing auction listings and persistence.
 */
public class AuctionService {

    private final OpaliumTradePlugin plugin;
    private final List<AuctionListing> listings = new ArrayList<>();
    private final File dataFile;
    private final int maxListingsPerPlayer;

    public AuctionService(OpaliumTradePlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "listings.yml");
        this.maxListingsPerPlayer = plugin.getConfig().getInt("auction.max-listings-per-player", 5);
    }

    public List<AuctionListing> getListings() {
        return List.copyOf(listings);
    }

    public boolean canCreateListing(UUID playerId) {
        return listings.stream().filter(listing -> listing.getSeller().equals(playerId)).count() < maxListingsPerPlayer;
    }

    public AuctionListing addListing(UUID seller, ItemStack stack, double price) {
        AuctionListing listing = new AuctionListing(UUID.randomUUID(), seller, stack.clone(), price, System.currentTimeMillis());
        listings.add(listing);
        return listing;
    }

    public void removeListing(UUID listingId) {
        listings.removeIf(listing -> listing.getId().equals(listingId));
    }

    public Optional<AuctionListing> getListing(UUID listingId) {
        return listings.stream().filter(listing -> listing.getId().equals(listingId)).findFirst();
    }

    public void loadListings() {
        if (!dataFile.exists()) {
            return;
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        ConfigurationSection section = config.getConfigurationSection("listings");
        if (section == null) {
            return;
        }

        for (String key : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(key);
            if (entry == null) {
                continue;
            }
            String sellerRaw = entry.getString("seller");
            if (sellerRaw == null) {
                continue;
            }
            UUID id = UUID.fromString(key);
            UUID seller = UUID.fromString(sellerRaw);
            double price = entry.getDouble("price");
            long created = entry.getLong("created");
            ItemStack item = entry.getItemStack("item");
            if (item == null) {
                continue;
            }
            listings.add(new AuctionListing(id, seller, item, price, created));
        }
    }

    public void saveListings() {
        if (!dataFile.getParentFile().exists()) {
            dataFile.getParentFile().mkdirs();
        }
        YamlConfiguration config = new YamlConfiguration();
        ConfigurationSection section = config.createSection("listings");

        for (AuctionListing listing : listings) {
            ConfigurationSection entry = section.createSection(listing.getId().toString());
            entry.set("seller", listing.getSeller().toString());
            entry.set("price", listing.getPrice());
            entry.set("created", listing.getCreatedAt());
            entry.set("item", listing.getItem());
        }

        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().warning("Konnte listings.yml nicht speichern: " + e.getMessage());
        }
    }
}
