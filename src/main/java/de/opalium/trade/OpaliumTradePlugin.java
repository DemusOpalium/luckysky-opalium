package de.opalium.trade;

import com.earth2me.essentials.Worth;
import net.ess3.api.IEssentials;
import de.opalium.trade.auction.AuctionCommand;
import de.opalium.trade.auction.AuctionGui;
import de.opalium.trade.auction.AuctionListener;
import de.opalium.trade.auction.AuctionService;
import de.opalium.trade.sell.SellShopCommand;
import de.opalium.trade.sell.SellShopGui;
import de.opalium.trade.sell.SellShopListener;
import de.opalium.trade.sell.SellShopService;
import de.opalium.trade.util.MessageUtil;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public class OpaliumTradePlugin extends JavaPlugin {

    private Economy economy;
    private IEssentials essentials;
    private SellShopService sellShopService;
    private AuctionService auctionService;
    private SellShopGui sellShopGui;
    private AuctionGui auctionGui;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        hookEconomy();
        hookEssentials();

        this.sellShopService = new SellShopService(this, essentials, economy);
        this.sellShopGui = new SellShopGui(this, sellShopService);

        this.auctionService = new AuctionService(this);
        this.auctionGui = new AuctionGui(this, auctionService);

        getServer().getPluginManager().registerEvents(new SellShopListener(this, sellShopService, sellShopGui), this);
        getServer().getPluginManager().registerEvents(new AuctionListener(auctionGui), this);

        if (getCommand("opalshop") != null) {
            getCommand("opalshop").setExecutor(new SellShopCommand(this, sellShopGui));
        }
        if (getCommand("opalauction") != null) {
            getCommand("opalauction").setExecutor(new AuctionCommand(this, auctionGui));
        }

        auctionService.loadListings();
    }

    @Override
    public void onDisable() {
        auctionService.saveListings();
    }

    private void hookEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().warning("Vault wurde nicht gefunden. Economy-Funktionen sind deaktiviert.");
            return;
        }

        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            getLogger().warning("Kein Economy-Provider über Vault verfügbar.");
            return;
        }

        economy = rsp.getProvider();
        getLogger().info("Economy-Provider gesetzt: " + economy.getName());
    }

    private void hookEssentials() {
        if (getServer().getPluginManager().getPlugin("Essentials") == null) {
            getLogger().warning("EssentialsX wurde nicht gefunden. Worth-basierte Verkäufe sind deaktiviert.");
            return;
        }
        try {
            this.essentials = (IEssentials) getServer().getPluginManager().getPlugin("Essentials");
            Worth worth = essentials.getWorth();
            if (worth == null) {
                getLogger().warning("EssentialsX Worth konnte nicht geladen werden. Verkäufe werden möglicherweise übersprungen.");
            }
        } catch (Exception ex) {
            getLogger().log(Level.WARNING, "Fehler beim Laden der EssentialsX API", ex);
            this.essentials = null;
        }
    }

    public Economy getEconomy() {
        return economy;
    }

    public IEssentials getEssentials() {
        return essentials;
    }

    public SellShopService getSellShopService() {
        return sellShopService;
    }

    public AuctionService getAuctionService() {
        return auctionService;
    }

    public String getColoredConfigString(String path) {
        return MessageUtil.color(getConfig().getString(path, ""));
    }
}
