package de.opalium.trade.auction;

import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class AuctionListing {
    private final UUID id;
    private final UUID seller;
    private final ItemStack item;
    private final double price;
    private final long createdAt;

    public AuctionListing(UUID id, UUID seller, ItemStack item, double price, long createdAt) {
        this.id = id;
        this.seller = seller;
        this.item = item;
        this.price = price;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getSeller() {
        return seller;
    }

    public ItemStack getItem() {
        return item;
    }

    public double getPrice() {
        return price;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
