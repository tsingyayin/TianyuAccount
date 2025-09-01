package cn.yxgeneral.weavestudio.tianyuaccount;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import cn.yxgeneral.weavestudio.tianyuaccount.model.TACBindData;

public class TACConfigManager {
    public static String SMTPHost;
    public static String SMTPPort;
    public static String SMTPUser;
    public static String SMTPPassword;
    public static int VerifyCodeLength;
    public static int VerifyCodeTimeout;
    public static int NoticeInterval;
    public static TACConfigManager instance;
    public static HashMap<UUID, TACBindData> BindStatus = new HashMap<>();
    public static ArrayList<Player> NotBindPlayers = new ArrayList<>();
    public static HashMap<Player, Integer> NoticeIntervalMap = new HashMap<>();
    public static Location AABBMin;
    public static Location AABBMax;
    public static Location TPBack;
    public TACConfigManager(){
        instance = this;
    }
    public static TACConfigManager getInstance(){
        return instance;
    }
    public void initConfig(){
        TianyuAccount.getInstance().saveDefaultConfig();
        SMTPHost = getConfigString("email.smtp");
        SMTPPort = getConfigString("email.port");
        SMTPUser = getConfigString("email.username");
        SMTPPassword = getConfigString("email.password");
        VerifyCodeLength = TianyuAccount.getInstance().getConfig().getInt("verify.length");
        VerifyCodeTimeout = TianyuAccount.getInstance().getConfig().getInt("verify.expire");
        NoticeInterval = TianyuAccount.getInstance().getConfig().getInt("verify.notice_interval")*20;
        float x_min = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.x_min");
        float z_min = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.z_min");
        float x_max = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.x_max");
        float z_max = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.z_max");
        World world = TianyuAccount.getInstance().getServer().getWorld(TianyuAccount.getInstance().getConfig().getString("verify.limit_area.world"));
        AABBMin = new Location(world, Math.min(x_min, x_max), 0, Math.min(z_min, z_max));
        AABBMax = new Location(world, Math.max(x_min, x_max), 0, Math.max(z_min, z_max));
        float x = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.tp_x");
        float y = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.tp_y");
        float z = (float)TianyuAccount.getInstance().getConfig().getDouble("verify.limit_area.tp_z");
        TPBack = new Location(world, x, y, z);
    }
    public void reloadConfig(){
        TianyuAccount.getInstance().reloadConfig();
        initConfig();
        TACVerifyService.getInstance().clearAll();
        TACMailService.getInstance().init();
    }
    public void addPlayerBindCache(Player player, TACBindData bindDataObject){
        if (player == null){
            return;
        }
        if (player.isOnline()) {
            BindStatus.put(player.getUniqueId(), bindDataObject);
            if (TACBindData.BindType.Unknown.equals(bindDataObject.Type)) {
                TianyuAccount.warning("Unbind player founded: " + player.getName());
                NotBindPlayers.add(player);
            } else {
                if (TACBindData.BindType.QQ.equals(bindDataObject.Type)){
                    TianyuAccount.info("QQ bind player founded: " + player.getName());
                }else if (TACBindData.BindType.Burner.equals(bindDataObject.Type)){
                    TianyuAccount.info("Burner bind player founded: " + player.getName());
                }
                NotBindPlayers.remove(player);
                NoticeIntervalMap.remove(player);
            }
        }
    }
    public void removePlayerBindCache(Player player){
        BindStatus.remove(player.getUniqueId());
        NotBindPlayers.remove(player);
    }
    public void removeNotBindPlayer(Player player){
        NotBindPlayers.remove(player);
    }
    public static String getConfigString(String path){
        return TianyuAccount.getInstance().getConfig().getString(path);
    }
    public static List<String> getConfigStringList(String path){
        return TianyuAccount.getInstance().getConfig().getStringList(path);
    }
    public static List<String> getConfigKeys(String path){
        return new ArrayList<>(TianyuAccount.getInstance().getConfig().getConfigurationSection(path).getKeys(false));
    }
    public static FileConfiguration getConfig(){
        return TianyuAccount.getInstance().getConfig();
    }
    public static String getMessage(String path){
        return applyColorCode(getConfigString(path));
    }
    public void sendVerifyNotice(Player player){
        List<String> msg = TianyuAccount.getInstance().getConfig().getStringList("text.message.verify_notice");
        for (String s: msg){
            player.sendMessage(applyColorCode(s));
        }
    }
    public TACBindData.BindType getPlayerBindType(Player player){
        if (player.isOnline()){
            if (!BindStatus.containsKey(player.getUniqueId())){
                return TACBindData.BindType.Unknown;
            }
            return BindStatus.get(player.getUniqueId()).Type;
        }else{
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithUUID(player.getUniqueId().toString());
            return data != null ? data.Type : TACBindData.BindType.Unknown;
        }
    }
    public static String applyColorCode(String str){
        return str.replace("&", "§").replace("§§", "&");
    }

    public static String applyPlaceHolder(String str, @Nullable Player player){
        return PlaceholderAPI.setPlaceholders(player, str);
    }
}
