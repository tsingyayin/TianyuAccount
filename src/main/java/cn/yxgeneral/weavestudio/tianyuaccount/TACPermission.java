package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.util.List;

public class TACPermission {
    public static int checkBurnerAccountLimit(Player player){
        if (player == null){
            return 0;
        }
        List<String> Nodes = TACConfigManager.getConfigKeys("verify.max_burner_account");
        int max = TACConfigManager.getConfig().getInt("verify.max_burner_account.default");
        for (String node : Nodes){
            if (player.hasPermission("tianyuaccount.max_burner_account." + node)){
                int cmax = TACConfigManager.getInstance().getConfig().getInt("verify.max_burner_account." + node);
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
