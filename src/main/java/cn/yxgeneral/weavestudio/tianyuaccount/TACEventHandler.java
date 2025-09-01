package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import cn.yxgeneral.weavestudio.tianyuaccount.model.BindDataObject;
public class QBEventHandler implements Listener{
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event){
        BindDataObject data = AccountDBHelper.getInstance().queryOnlinePlayerBindData(event.getPlayer());
        ConfigManager.getInstance().addPlayerBindCahce(event.getPlayer(), data);
    }

    @EventHandler
    public void onPlayerQuit(PlayerJoinEvent event){
        ConfigManager.getInstance().removePlayerBindCache(event.getPlayer());
    }
}
