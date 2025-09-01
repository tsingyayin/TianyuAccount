package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.util.List;

public class QBPermission {
    public static int checkBurnerAccountLimit(Player player){
        List<String> Nodes = ConfigManager.getConfigKeys("verify.max_burner_account");
        int max = 0;
        for (String node : Nodes){
            if (player.hasPermission("tianyuaccount.max_burner_account." + node)){
                int cmax = ConfigManager.getInstance().getConfig().getInt("verify.max_burner_account." + node);
                if (cmax > max){
                    max = cmax;
                }
            }
        }
        return max;
    }
    public static boolean playerCanBind(Player player){
        return player.hasPermission("tianyuaccount.bind");
    }
    public static boolean playerCanQuery(Player player){
        return player.hasPermission("tianyuaccount.query");
    }
    public static boolean admin(Player player){
        return player.hasPermission("tianyuaccount.admin");
    }
}
