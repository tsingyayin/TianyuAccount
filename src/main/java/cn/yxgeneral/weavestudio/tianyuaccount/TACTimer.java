package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class QBTimer {
    private BukkitTask RunningTask = null;
    private TickLoop TickLoop = null;
    public static QBTimer instance;
    public QBTimer(){
        instance = this;
        TickLoop = new TickLoop();
        RunningTask = TickLoop.runTaskTimer(TianyuAccount.getInstance(), 0, 5);
    }
    public static QBTimer getInstance(){
        return instance;
    }
    public static class TickLoop extends BukkitRunnable{
        @Override
        public void run() {
            for(Player p: ConfigManager.NotBindPlayers){
                Location loc = p.getLocation();
                if (!loc.getWorld().equals(ConfigManager.AABBMin.getWorld()) ||
                        loc.getX() < ConfigManager.AABBMin.getX() ||
                        loc.getZ() < ConfigManager.AABBMin.getZ() ||
                        loc.getX() > ConfigManager.AABBMax.getX() ||
                        loc.getZ() > ConfigManager.AABBMax.getZ()){
                    p.teleport(ConfigManager.TPBack);
                    p.sendMessage(ConfigManager.getConfigString("verify.limit_area_message"));
                    ConfigManager.getInstance().sendVerifyNotice(p);
                }
            }
        }
    }
}
