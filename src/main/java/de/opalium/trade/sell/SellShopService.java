package de.opalium.trade.sell;

import com.earth2me.essentials.Worth;
import de.opalium.trade.OpaliumTradePlugin;
import de.opalium.trade.util.MessageUtil;
import net.milkbowl.vault.economy.Economy;
import net.ess3.api.IEssentials;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/**
 * Handles price calculation and selling logic for the Opalium Sell-Shop.
 */
public class SellShopService {

    private final OpaliumTradePlugin plugin;
    private final IEssentials essentials;
    private final Economy economy;
    private final double priceMultiplier;

    public SellShopService(OpaliumTradePlugin plugin, IEssentials essentials, Economy economy) {
        this.plugin = plugin;
        this.essentials = essentials;
        this.economy = economy;
        this.priceMultiplier = plugin.getConfig().getDouble("sellshop.price-multiplier", 1.0D);
    }

    public boolean isReady() {
        return essentials != null && economy != null && plugin.getConfig().getBoolean("sellshop.enabled", true);
    }

    /**
     * Attempts to sell the provided stack for the given player.
     *
     * @param player player executing the sale
     * @param stack  stack to sell
     * @return sale result description
     */
    public SellTransactionResult sellStack(Player player, ItemStack stack) {
        if (stack == null || stack.getType() == Material.AIR || stack.getAmount() <= 0) {
            return SellTransactionResult.noWorth();
        }

        Optional<BigDecimal> price = getWorthValue(stack);
        if (price.isEmpty()) {
            return SellTransactionResult.noWorth();
        }

        BigDecimal finalPrice = price.get().multiply(BigDecimal.valueOf(priceMultiplier));
        finalPrice = finalPrice.setScale(2, RoundingMode.HALF_UP);

        if (economy != null) {
            economy.depositPlayer(player, finalPrice.doubleValue());
        }

        String msg = plugin.getConfig().getString("sellshop.messages.sold_single", "");
        msg = MessageUtil.replace(msg, "%amount%", String.valueOf(stack.getAmount()));
        msg = MessageUtil.replace(msg, "%item%", formatItemName(stack));
        msg = MessageUtil.replace(msg, "%price%", finalPrice.toPlainString());
        player.sendMessage(MessageUtil.color(msg));

        return SellTransactionResult.sold(stack.getAmount(), finalPrice.doubleValue());
    }

    /**
     * Sells all items that have a worth value in the player's inventory.
     *
     * @param player player executing the sale
     * @return total sale info
     */
    public SellTransactionResult sellAll(Player player) {
        double totalPrice = 0D;
        int totalItems = 0;

        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            ItemStack stack = contents[slot];
            if (stack == null || stack.getType() == Material.AIR) {
                continue;
            }

            Optional<BigDecimal> price = getWorthValue(stack);
            if (price.isEmpty()) {
                continue;
            }

            BigDecimal finalPrice = price.get().multiply(BigDecimal.valueOf(priceMultiplier));
            finalPrice = finalPrice.setScale(2, RoundingMode.HALF_UP);

            totalPrice += finalPrice.doubleValue();
            totalItems += stack.getAmount();

            player.getInventory().setItem(slot, null);
        }

        if (totalItems > 0 && economy != null) {
            economy.depositPlayer(player, totalPrice);
        }

        return SellTransactionResult.sold(totalItems, totalPrice);
    }

    private Optional<BigDecimal> getWorthValue(ItemStack stack) {
        if (essentials == null) {
            return Optional.empty();
        }
        try {
            Worth worth = essentials.getWorth();
            if (worth == null) {
                return Optional.empty();
            }
            BigDecimal price = worth.getPrice(stack);
            return Optional.ofNullable(price);
        } catch (Exception ex) {
            plugin.getLogger().log(java.util.logging.Level.WARNING, "Fehler beim Abfragen des Item-Werts", ex);
            return Optional.empty();
        }
    }

    private String formatItemName(ItemStack stack) {
        if (stack.hasItemMeta() && Objects.requireNonNull(stack.getItemMeta()).hasDisplayName()) {
            return Objects.requireNonNull(stack.getItemMeta().getDisplayName());
        }
        return stack.getType().name().toLowerCase().replace('_', ' ');
    }
}
