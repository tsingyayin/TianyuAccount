package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.command.*;
import org.bukkit.entity.Player;

import java.util.List;

import cn.yxgeneral.weavestudio.tianyuaccount.model.BindDataObject;

public class CommandHandler implements CommandExecutor, TabCompleter{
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
                        if (!QBPermission.admin((Player) sender)){
                            sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                            return false;
                        }
                    }
                    ConfigManager.getInstance().reloadConfig();
                    sender.sendMessage(ConfigManager.getMessage("text.message.reload_config"));
                    break;
//                case "delqq":
//                    caseDelQQ(sender, args);
//                    break;
//                case "delplayer":
//                    caseDelPlayer(sender, args);
//                    break;
            }
            return true;
        }
        return false;
    }
    public void caseVerify(CommandSender sender, String[] args){
        if (sender instanceof ConsoleCommandSender){
            sender.sendMessage(ConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (args.length == 2){
            VerifyCode.getInstance().playerVerify((Player) sender, args[1]);
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.verify_failed"));
        }
    }
    public void caseQQ(CommandSender sender, String[] args) {
        if (sender instanceof ConsoleCommandSender) {
            sender.sendMessage(ConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (sender instanceof Player) {
            if (!QBPermission.playerCanBind((Player) sender)) {
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
            if (args.length == 2) {
                String code = VerifyCode.getInstance().doMainAccountBind((Player) sender, args[1]);
                if (!code.isEmpty()) {
                    TACMailService.getInstance().sendVerifyCode(args[1], code, sender.getName(), "", true);
                    sender.sendMessage(ConfigManager.getMessage("text.message.verify_code_sent").replace("{QQ}", args[1]));
                }
            } else {
                sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
            }
        }
    }
    public void casePlayer(CommandSender sender, String[] args){
        if (sender instanceof ConsoleCommandSender){
            sender.sendMessage(ConfigManager.getMessage("text.message.console_not_allowed"));
        }
        if (sender instanceof Player){
            if (!QBPermission.playerCanBind((Player) sender)){
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2){
            BindDataObject data = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(args[1]);
            if (data != null ){
                if (data.Type.equals(BindDataObject.QQBindType.QQ)){
                    String code = VerifyCode.getInstance().doBurnerAccountBind((Player) sender, data.Data);
                    if (!code.isEmpty()){
                        TACMailService.getInstance().sendVerifyCode(data.Data, code, args[1], sender.getName(),false);
                        sender.sendMessage(ConfigManager.getMessage("text.message.verify_code_sent").replace("{QQ}", data.Data));
                    }
                }else{
                    sender.sendMessage(ConfigManager.getMessage("text.message.verify_main_account_not_main"));
                }
            }else{
                sender.sendMessage(ConfigManager.getMessage("text.message.verify_main_account_not_found"));
            }
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseGetQQ(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!QBPermission.playerCanQuery((Player) sender)){
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2) {
            BindDataObject data = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithQQ(args[1]);
            if (data == null){
                sender.sendMessage(ConfigManager.getMessage("text.message.qq_bind_not_found"));
                return;
            }
            sender.sendMessage(ConfigManager.getMessage("text.message.query.main_account")
                    .replace("{MainAccount}", data.UserName)
                    .replace("{QQ}", data.Data)
            );
            List<BindDataObject> burners = AccountDBHelper.getInstance().queryBurnedAccount(data.UUID);
            if (burners.size()!=0){
                String names = "";
                for (BindDataObject burner:burners){
                    names += burner.UserName + " ";
                }
                sender.sendMessage(ConfigManager.getMessage("text.message.query.burner_account")
                        .replace("{BurnerAccount}", names)
                );
            }
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseGetPlayer(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!QBPermission.playerCanQuery((Player) sender)){
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 2){
            BindDataObject data = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(args[1]);
            if (data == null){
                sender.sendMessage(ConfigManager.getMessage("text.message.player_bind_not_found"));
                return;
            }
            if (data.Type.equals(BindDataObject.QQBindType.Burner)){
                data = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithUUID(data.Data);
            }
            sender.sendMessage(ConfigManager.getMessage("text.message.query.main_account")
                    .replace("{MainAccount}", data.UserName)
                    .replace("{QQ}", data.Data)
            );
            List<BindDataObject> burners = AccountDBHelper.getInstance().queryBurnedAccount(data.UUID);
            if (burners.size()!=0){
                String names = "";
                for (BindDataObject burner:burners){
                    names += burner.UserName + " ";
                }
                sender.sendMessage(ConfigManager.getMessage("text.message.query.burner_account")
                        .replace("{BurnerAccount}", names)
                );
            }
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseAddQQ(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!QBPermission.admin((Player) sender)){
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 3){
            String UserName = args[2];
            String UUID = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(UserName).UUID;
            if (AccountDBHelper.getInstance().addData(new BindDataObject(UUID, UserName, BindDataObject.QQBindType.QQ, args[1]))){
                sender.sendMessage(ConfigManager.getMessage("text.message.verify_success_normal"));
            }else{
                sender.sendMessage(ConfigManager.getMessage("text.message.failed_for_bind"));
            }
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void caseAddPlayer(CommandSender sender, String[] args){
        if (sender instanceof Player){
            if (!QBPermission.admin((Player) sender)){
                sender.sendMessage(ConfigManager.getMessage("text.message.no_permission"));
                return;
            }
        }
        if (args.length == 3){
            String UUID_Main = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(args[1]).UUID;
            String UUID_Burner = AccountDBHelper.getInstance().queryOfflinePlayerBindDataWithName(args[2]).UUID;
            if (AccountDBHelper.getInstance().addData(new BindDataObject(UUID_Burner, args[2], BindDataObject.QQBindType.Burner, UUID_Main))){
                sender.sendMessage(ConfigManager.getMessage("verify_success_burner").replace("{PlayerName}", args[2]));
            }else{
                sender.sendMessage(ConfigManager.getMessage("text.message.failed_for_bind"));
            }
        }else{
            sender.sendMessage(ConfigManager.getMessage("text.message.command_error"));
        }
    }
    public void sendHelpMessage(CommandSender sender){
        List<String> msgs = ConfigManager.getConfigStringList("text.command.help");
        for(String msg:msgs){
            sender.sendMessage(ConfigManager.applyColorCode(msg));
        }
    }
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("tianyuqqbinder")){
            if (args.length == 1){
                return List.of("help", "verify", "qq", "player", "getqq", "getplayer", "addqq", "addplayer", "reload");
            }
            if (args.length >= 2){
                switch (args[0]){
                    case "verify":
                        return List.of("你的验证码");
                    case "qq":
                        return List.of("你的QQ号");
                    case "player":
                        return List.of("主账户名称");
                    case "getqq":
                        return List.of("待查询的QQ");
                    case "getplayer":
                        return List.of("待查询的玩家名");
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
