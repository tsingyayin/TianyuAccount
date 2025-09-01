package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.util.HashMap;

import cn.yxgeneral.weavestudio.tianyuaccount.model.TACBindData;
public class TACVerifyService {
    HashMap<Player, String> VerifyCodeMap = new HashMap<>();
    HashMap<Player, Long> CreateEpochMap = new HashMap<>();
    HashMap<Player, TACBindData> BindPlayerMap = new HashMap<>();
    public static TACVerifyService instance;
    public TACVerifyService(){
        instance = this;
    }
    public void clearAll(){
        VerifyCodeMap.clear();
        CreateEpochMap.clear();
        BindPlayerMap.clear();
    }
    public static TACVerifyService getInstance(){
        return instance;
    }
    public boolean isVerifyCodeExist(Player player){
        if (VerifyCodeMap.containsKey(player)){
            if (System.currentTimeMillis() - CreateEpochMap.get(player) < TACConfigManager.VerifyCodeTimeout * 1000L) {
                return true;
            }else{
                VerifyCodeMap.remove(player);
                return false;
            }
        }
        return false;
    }
    public boolean checkVerifyCode(Player player, String code){
        if (isVerifyCodeExist(player)){
            boolean result = VerifyCodeMap.get(player).equals(code);
            if (result){
                VerifyCodeMap.remove(player);
                CreateEpochMap.remove(player);
                return true;
            }
        }
        return false;
    }
    public String doMainAccountBind(Player player, String qq){
        if (BindPlayerMap.containsKey(player)){
            BindPlayerMap.remove(player);
        }
        if (isVerifyCodeExist(player)){
            player.sendMessage(TACConfigManager.getMessage("text.message.verify_not_expired"));
            return "";
        }
        TACBindData data = new TACBindData(
                player.getUniqueId().toString(),
                player.getName(),
                TACBindData.BindType.QQ,
                qq
            );
        BindPlayerMap.put(player, data);
        return spawnVerifyCode(player);
    }
    public String doBurnerAccountBind(Player player, String playerName){
        if (BindPlayerMap.containsKey(player)){
            BindPlayerMap.remove(player);
        }
        if (isVerifyCodeExist(player)){
            player.sendMessage(TACConfigManager.getMessage("text.message.verify_not_expired"));
            return "";
        }
        String MainAccountUUID = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(playerName).UUID;
        TACBindData data = new TACBindData(
                player.getUniqueId().toString(),
                player.getName(),
                TACBindData.BindType.Burner,
                MainAccountUUID
        );
        BindPlayerMap.put(player, data);
        return spawnVerifyCode(player);
    }
    private String spawnVerifyCode(Player player){
        String code = "";
        for (int i = 0; i < TACConfigManager.VerifyCodeLength; i++){
            code += (int)(Math.random() * 10);
        }
        VerifyCodeMap.put(player, code);
        CreateEpochMap.put(player, System.currentTimeMillis());
        return code;
    }
    public void bindVerify(Player player){
        if (BindPlayerMap.containsKey(player)) {
            if (TACDatabase.getInstance().addData(BindPlayerMap.get(player))) {
                TACConfigManager.getInstance().addPlayerBindCache(player, BindPlayerMap.get(player));
                switch (BindPlayerMap.get(player).Type) {
                    case QQ:
                        player.sendMessage(
                                TACConfigManager.getMessage("text.message.verify_success_normal")
                                        .replace("{QQ}", BindPlayerMap.get(player).Data)
                        );
                        break;
                    case Burner:
                        player.sendMessage(
                                TACConfigManager.getMessage("text.message.verify_success_burner")
                                        .replace("{PlayerName}",
                                                TACDatabase.getInstance().queryOfflinePlayerBindDataWithUUID(
                                                        BindPlayerMap.get(player).Data).UserName)
                        );
                        break;
                }
                BindPlayerMap.remove(player);
            } else {
                player.sendMessage(TACConfigManager.getMessage("text.message.failed_for_bind"));
            }
        }
    }
}
