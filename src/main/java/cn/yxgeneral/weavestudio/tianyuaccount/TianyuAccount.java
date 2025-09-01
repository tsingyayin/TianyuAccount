package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class TianyuAccount extends JavaPlugin {
    static TianyuAccount instance;
    static TACCommandHandler commandHandler;
    static TACEventHandler eventHandler;
    @Override
    public void onEnable() {
        // Plugin startup logic
        instance = this;
        if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            info("PlaceholderAPI found, enabling PlaceholderAPI support...");
            new TACPAPIExpansion().register();
        }
        new TACConfigManager();
        TACConfigManager.getInstance().initConfig();
        new TACDatabase();
        new TACMailService();
        new TACVerifyService();
        new TACTimer();
        eventHandler = new TACEventHandler();
        getServer().getPluginManager().registerEvents(eventHandler, this);
        commandHandler = new TACCommandHandler();
        getCommand("tianyuaccount").setExecutor(commandHandler);
        getCommand("tianyuaccount").setTabCompleter(commandHandler);

        info("Tianyu Account enabled!");
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        TACDatabase.getInstance().close();
    }
    static public TianyuAccount getInstance(){
        return instance;
    }
    static public void error(String error){
        instance.getLogger().severe(error);
    }
    static public void warning(String warning){
        instance.getLogger().warning(warning);
    }
    static public void info(String info){
        instance.getLogger().info(info);
    }
}
