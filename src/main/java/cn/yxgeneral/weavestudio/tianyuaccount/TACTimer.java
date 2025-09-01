package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import fr.xephi.authme.api.v3.AuthMeApi;
public class TACTimer {
    private BukkitTask RunningTask;
    private TickLoop TickLoop;
    private static TACTimer instance;
    public static AuthMeApi AuthMeAPI;
    public TACTimer(){
        instance = this;
        TickLoop = new TickLoop();
        RunningTask = TickLoop.runTaskTimer(TianyuAccount.getInstance(), 0, 5);
        AuthMeAPI = AuthMeApi.getInstance();
    }
    public static TACTimer getInstance(){
        return instance;
    }
    public static class TickLoop extends BukkitRunnable{
        @Override
        public void run() {
            for(Player p: TACConfigManager.NotBindPlayers){
                if (!AuthMeAPI.isAuthenticated(p)){
                    continue;
                }
                Location loc = p.getLocation();
                if (!TACConfigManager.NoticeIntervalMap.containsKey(p)){
                    TACConfigManager.NoticeIntervalMap.put(p, TACConfigManager.NoticeInterval);
                }
                if (!loc.getWorld().equals(TACConfigManager.AABBMin.getWorld()) ||
                        loc.getX() < TACConfigManager.AABBMin.getX() ||
                        loc.getZ() < TACConfigManager.AABBMin.getZ() ||
                        loc.getX() > TACConfigManager.AABBMax.getX() ||
                        loc.getZ() > TACConfigManager.AABBMax.getZ()){
                    p.teleport(TACConfigManager.TPBack);
                    p.sendMessage(TACConfigManager.applyColorCode(TACConfigManager.getConfigString("verify.limit_area_message")));
                    TACConfigManager.NoticeIntervalMap.put(p, 0);
                    TACConfigManager.getInstance().sendVerifyNotice(p);
                }
                int interval = TACConfigManager.NoticeIntervalMap.get(p);
                if (interval >= TACConfigManager.NoticeInterval){
                    TACConfigManager.getInstance().sendVerifyNotice(p);
                    TACConfigManager.NoticeIntervalMap.put(p, 0);
                }else{
                    TACConfigManager.NoticeIntervalMap.put(p, interval + 5);
                }
            }
        }
    }
}
