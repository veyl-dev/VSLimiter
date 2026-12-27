package studio.veyl.vslimiter;

import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;

public final class VSLimiterPlugin extends JavaPlugin {
    private DataStore dataStore;
    private LimiterManager limiterManager;
    private LimiterGui gui;

    @Override public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "messages.yml").exists()) saveResource("messages.yml", false);
        dataStore = new DataStore(this);
        dataStore.load();
        limiterManager = new LimiterManager(this, dataStore);
        gui = new LimiterGui(this, limiterManager, dataStore);
        getServer().getPluginManager().registerEvents(new LimiterListener(this, limiterManager, gui), this);
        LimiterCommand command = new LimiterCommand(this, limiterManager, gui, dataStore);
        getCommand("vslimiter").setExecutor(command);
        getCommand("vslimiter").setTabCompleter(command);
        getCommand("vslang").setExecutor(command);
        getCommand("vslang").setTabCompleter(command);
        limiterManager.startTasks();
        getLogger().info("VSLimiter v" + getDescription().getVersion() + " enabled.");
    }
    @Override public void onDisable() {
        if (limiterManager != null) limiterManager.shutdown();
        if (dataStore != null) dataStore.save();
    }
    public void reloadPlugin() { reloadConfig(); dataStore.reloadMessages(); limiterManager.reloadSettings(); }
    public net.kyori.adventure.text.Component color(String text) {
        return net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer.legacyAmpersand().deserialize(text == null ? "" : text);
    }
    public String prefix(org.bukkit.entity.Player player) { return getConfig().getString("messages.prefix", "&8&lVS&b&lLIMITER &8» "); }
    public LimiterManager limiter() { return limiterManager; }
    public LimiterGui gui() { return gui; }
    public DataStore data() { return dataStore; }
}