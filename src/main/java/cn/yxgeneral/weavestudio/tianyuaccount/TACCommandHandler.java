package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

import cn.yxgeneral.weavestudio.tianyuaccount.model.TACBindData;

public class TACCommandHandler implements CommandExecutor, TabCompleter{
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if(command.getName().equalsIgnoreCase("tianyuaccount")){
            if(args.length==0){
                sendHelpMessage(sender);
                return true;
            }
            switch(args[0]){
                case "help":
                    sendHelpMessage(sender);
                    break;
                case "verify":
                    caseVerify(sender, args);
                    break;
                case "bind":
                    if (args.length == 1){
                        return false;
                    }
                    switch (args[1]){
                        case "qq":
                            caseQQ(sender, args);
                            break;
                        case "player":
                            casePlayer(sender, args);
                            break;
                        default:
                            return false;
                    }
                    break;
                case "getqq":
                    caseGetQQ(sender, args);
                    break;
                case "getplayer":
                    caseGetPlayer(sender, args);
                    break;
                case "addqq":
                    caseAddQQ(sender, args);
                    break;
                case "addplayer":
                    caseAddPlayer(sender, args);
                    break;
                case "reload":
                    if (sender instanceof Player){
                        if (!TACPermission.admin((Player) sender)){
                            sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                            return false;
                        }
                    }
                    TACConfigManager.getInstance().reloadConfig();
                    sender.sendMessage(TACConfigManager.getMessage("text.message.reload_config"));
                    break;
               case "delqq":
                    caseDelQQ(sender, args);
                    break;
                case "delplayer":
                    caseDelPlayer(sender, args);
                    break;
            }
            return true;
        }
        return false;
    }
    public void caseVerify(CommandSender sender, String[] args){
        if (sender instanceof ConsoleCommandSender){
            sender.sendMessage(TACConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (args.length == 2){
            if (TACVerifyService.getInstance().checkVerifyCode((Player) sender, args[1])) {
                TACVerifyService.getInstance().bindVerify((Player) sender);
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.verify_failed"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.verify_failed"));
        }
    }
    public void caseQQ(CommandSender sender, String[] args) {
        if (sender instanceof ConsoleCommandSender) {
            sender.sendMessage(TACConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (sender instanceof Player) {
            if (!TACPermission.playerCanBind((Player) sender)) {
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
            if (args.length == 3) {
                String code = TACVerifyService.getInstance().doMainAccountBind((Player) sender, args[2]);
                if (!code.isEmpty()) {
                    TACMailService.getInstance().sendVerifyCode(args[2], code, sender.getName(), "", true);
                    sender.sendMessage(TACConfigManager.getMessage("text.message.verify_code_sent").replace("{QQ}", args[2]));
                }
            } else {
                sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
            }
        }
    }
    public void casePlayer(CommandSender sender, String[] args){
        if (sender instanceof ConsoleCommandSender){
            sender.sendMessage(TACConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (sender instanceof Player){
            if (!TACPermission.playerCanBind((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 3){
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(args[2]);
            if (data != null ){
                if (data.Type.equals(TACBindData.BindType.QQ)){
                    String code = TACVerifyService.getInstance().doBurnerAccountBind((Player) sender, data.UserName);
                    if (!code.isEmpty()){
                        TACMailService.getInstance().sendVerifyCode(data.Data, code, args[2], sender.getName(),false);
                        sender.sendMessage(TACConfigManager.getMessage("text.message.verify_code_sent").replace("{QQ}", data.Data));
                    }
                }else{
                    sender.sendMessage(TACConfigManager.getMessage("text.message.verify_main_account_not_main"));
                }
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.verify_main_account_not_found"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseGetQQ(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.playerCanQuery((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2) {
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithQQ(args[1]);
            if (data == null){
                sender.sendMessage(TACConfigManager.getMessage("text.message.qq_bind_not_found"));
                return;
            }
            sender.sendMessage(TACConfigManager.getMessage("text.message.query.main_account")
                    .replace("{MainAccount}", data.UserName)
                    .replace("{QQ}", data.Data)
            );
            List<TACBindData> burners = TACDatabase.getInstance().queryBurnedAccount(data.UUID);
            if (burners.size()!=0){
                String names = "";
                for (TACBindData burner:burners){
                    names += burner.UserName + " ";
                }
                sender.sendMessage(TACConfigManager.getMessage("text.message.query.burner_account")
                        .replace("{BurnerAccount}", names)
                );
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseGetPlayer(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.playerCanQuery((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2){
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(args[1]);
            if (data == null){
                sender.sendMessage(TACConfigManager.getMessage("text.message.player_bind_not_found"));
                return;
            }
            if (data.Type.equals(TACBindData.BindType.Burner)){
                data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithUUID(data.Data);
            }
            sender.sendMessage(TACConfigManager.getMessage("text.message.query.main_account")
                    .replace("{MainAccount}", data.UserName)
                    .replace("{QQ}", data.Data)
            );
            List<TACBindData> burners = TACDatabase.getInstance().queryBurnedAccount(data.UUID);
            if (burners.size()!=0){
                String names = "";
                for (TACBindData burner:burners){
                    names += burner.UserName + " ";
                }
                sender.sendMessage(TACConfigManager.getMessage("text.message.query.burner_account")
                        .replace("{BurnerAccount}", names)
                );
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseAddQQ(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.admin((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 3){
            String UserName = args[2];
            String UUID = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(UserName).UUID;
            if (TACDatabase.getInstance().addData(new TACBindData(UUID, UserName, TACBindData.BindType.QQ, args[1]))){
                sender.sendMessage(TACConfigManager.getMessage("text.message.verify_success_normal")
                        .replace("{QQ}", args[1]));
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.failed_for_bind"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseAddPlayer(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.admin((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 3){
            String UUID_Main = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(args[1]).UUID;
            String UUID_Burner = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(args[2]).UUID;
            if (TACDatabase.getInstance().addData(new TACBindData(UUID_Burner, args[2], TACBindData.BindType.Burner, UUID_Main))){
                sender.sendMessage(TACConfigManager.getMessage("text.message.verify_success_burner").replace("{PlayerName}", args[1]));
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.failed_for_bind"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseDelQQ(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.admin((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2){
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithQQ(args[1]);
            if (TACDatabase.getInstance().removeDataByQQ(args[1])){
                data.Type = TACBindData.BindType.Unknown;
                data.Data = "";
                TACConfigManager.getInstance().addPlayerBindCache(
                        Bukkit.getPlayer(data.UUID), data
                );
                sender.sendMessage(TACConfigManager.getMessage("text.message.del_success"));
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.del_failed"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseDelPlayer(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!TACPermission.admin((Player) sender)){
                sender.sendMessage(TACConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2){
            TACBindData data = TACDatabase.getInstance().queryOfflinePlayerBindDataWithName(args[1]);
            if (TACDatabase.getInstance().removeDataByName(args[1])){
                data.Type = TACBindData.BindType.Unknown;
                data.Data = "";
                TACConfigManager.getInstance().addPlayerBindCache(
                        Bukkit.getPlayer(data.UUID), data
                );
                sender.sendMessage(TACConfigManager.getMessage("text.message.del_success"));
            }else{
                sender.sendMessage(TACConfigManager.getMessage("text.message.del_failed"));
            }
        }else{
            sender.sendMessage(TACConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void sendHelpMessage(CommandSender sender){
        List<String> msgs = TACConfigManager.getConfigStringList("text.command.help");
        for(String msg:msgs){
            sender.sendMessage(TACConfigManager.applyColorCode(msg));
        }
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("tianyuaccount")){
            if (args.length == 1){
                return List.of("help", "verify", "bind", "player", "getqq", "getplayer", "addqq", "addplayer",
                        "delqq", "delplayer", "reload");
            }
            if (args.length >= 2){
                switch (args[0]){
                    case "bind":
                        if (args.length == 2){
                            return List.of("qq", "player");
                        }
                        if (args.length == 3){
                            switch (args[1]){
                                case "qq":
                                    return List.of("要绑定的QQ号");
                                case "player":
                                    return List.of("要绑定的主账户ID");
                            }
                        }
                        break;
                    case "verify":
                        return List.of("你的验证码");
                    case "getqq":
                        return List.of("待查询的QQ");
                    case "getplayer":
                        ArrayList<String> names = new ArrayList<>();
                        for (Player p : Bukkit.getOnlinePlayers()){
                            names.add(p.getName());
                        }
                        names.add("待查询的玩家名");
                        return names;
                    case "addqq":
                        return List.of("QQ号 主账户名称");
                    case "addplayer":
                        return List.of("主账户名称 小号名称");
                }
            }
        }
        return null;
    }
}
