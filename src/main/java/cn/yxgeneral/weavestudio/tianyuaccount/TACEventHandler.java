package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.*;

import cn.yxgeneral.weavestudio.tianyuaccount.model.TACBindData;
public class TACEventHandler implements Listener{
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){
        TianyuAccount.info("Player " + event.getPlayer().getName() + " joined the server.");
        TACBindData data = TACDatabase.getInstance().queryOnlinePlayerBindData(event.getPlayer());
        TACConfigManager.getInstance().addPlayerBindCache(event.getPlayer(), data);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){
        TianyuAccount.info("Player " + event.getPlayer().getName() + " left the server.");
        TACConfigManager.getInstance().removePlayerBindCache(event.getPlayer());
    }
}
