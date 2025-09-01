package cn.yxgeneral.weavestudio.tianyuaccount;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;

public class TACPAPIExpansion extends PlaceholderExpansion {
    @Override
    public String getIdentifier() {
        return "tianyuaccount";
    }

    @Override
    public String getAuthor() {
        return "YXGeneral";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public String onPlaceholderRequest(Player player, String identifier) {
        if (player == null){
            return "";
        }
        String[] Paras = identifier.split("_");
        if (Paras.length == 1){
            if (Paras[0].equals("bind")){
                switch (TACConfigManager.getInstance().getPlayerBindType(player)){
                    case QQ:
                        return "QQ";
                    case Burner:
                        return "Burner";
                    default:
                        return "Unknown";
                }
            }
        }
        return "";
    }
}
