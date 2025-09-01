package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.UUID;

import cn.yxgeneral.weavestudio.tianyuaccount.model.BindDataObject;
public class VerifyCode {
    HashMap<Player, String> VerifyCodeMap = new HashMap<>();
    HashMap<Player, Long> CreateEpochMap = new HashMap<>();
    HashMap<Player, BindDataObject> VerifyPlayerMap = new HashMap<>();
    public static VerifyCode instance;
    public VerifyCode(){
        instance = this;
    }
    public void clearAll(){
        VerifyCodeMap.clear();
        CreateEpochMap.clear();
        VerifyPlayerMap.clear();
    }
    public static VerifyCode getInstance(){
        return instance;
    }
    public boolean verifyCodeExist(Player player){
        if (VerifyCodeMap.containsKey(player)){
            if (System.currentTimeMillis() - CreateEpochMap.get(player) < ConfigManager.VerifyCodeTimeout * 1000L) {
                return true;
            }else{
                VerifyCodeMap.remove(player);
                return false;
            }
        }
        return false;
    }
    public String doMainAccountBind(Player player, String qq){
        if (VerifyPlayerMap.containsKey(player)){
            VerifyPlayerMap.remove(player);
        }
        if (verifyCodeExist(player)){
            player.sendMessage(ConfigManager.getMessage("text.message.verify_not_expired"));
            return "";
        }
        BindDataObject data = new BindDataObject(
                player.getUniqueId().toString(),
                player.getName(),
                BindDataObject.QQBindType.QQ,
                qq
            );
        VerifyPlayerMap.put(player, data);
        return spawnVerifyCode(player);
    }
    public String doBurnerAccountBind(Player player, String playerName){
        if (VerifyPlayerMap.containsKey(player)){
            VerifyPlayerMap.remove(player);
        }
        if (verifyCodeExist(player)){
            player.sendMessage(ConfigManager.getMessage("text.message.verify_not_expired"));
            return "";
        }
        String MainAccountUUID = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(playerName).UUID;
        BindDataObject data = new BindDataObject(
                player.getUniqueId().toString(),
                player.getName(),
                BindDataObject.QQBindType.Burner,
                MainAccountUUID
        );
        VerifyPlayerMap.put(player, data);
        return spawnVerifyCode(player);
    }
    private String spawnVerifyCode(Player player){
        String code = "";
        for (int i = 0; i < ConfigManager.VerifyCodeLength; i++){
            code += (int)(Math.random() * 10);
        }
        VerifyCodeMap.put(player, code);
        CreateEpochMap.put(player, System.currentTimeMillis());
        return code;
    }
    public void playerVerify(Player player, String code) {
        if (VerifyCodeMap.containsKey(player)) {
            if (VerifyCodeMap.get(player).equals(code)) {
                if (System.currentTimeMillis() - CreateEpochMap.get(player) < ConfigManager.VerifyCodeTimeout * 1000) {
                    if (AccountDBHelper.getInstance().addData(VerifyPlayerMap.get(player))) {
                        ConfigManager.getInstance().addPlayerBindCahce(player, VerifyPlayerMap.get(player));
                        switch (VerifyPlayerMap.get(player).Type) {
                            case QQ:
                                player.sendMessage(
                                        ConfigManager.getMessage("text.message.verify_success_normal")
                                                .replace("{QQ}", VerifyPlayerMap.get(player).Data)
                                );
                                break;
                            case Burner:
                                player.sendMessage(
                                        ConfigManager.getMessage("text.message.verify_success_burner")
                                                .replace("{PlayerName}",
                                                        AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithUUID(
                                                                VerifyPlayerMap.get(player).Data
                                                        ).UserName
                                                )
                                );
                                break;
                        }
                        VerifyCodeMap.remove(player);
                        CreateEpochMap.remove(player);
                        VerifyPlayerMap.remove(player);
                    }else{
                        player.sendMessage(ConfigManager.getMessage("text.message.failed_for_bind"));
                    }
                }else{
                    player.sendMessage(ConfigManager.getMessage("text.message.verify_failed"));
                }
            }else{
                player.sendMessage(ConfigManager.getMessage("text.message.verify_failed"));
            }
        }else{
            player.sendMessage(ConfigManager.getMessage("text.message.verify_failed"));
        }
    }
}
