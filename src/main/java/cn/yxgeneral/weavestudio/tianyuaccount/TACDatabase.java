package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import cn.yxgeneral.weavestudio.tianyuaccount.model.BindDataObject;
/*
* AccountDBHelper
* | uuid | username | type | value |
* |------|----------|------|-------|
* | TEXT | TEXT     | TEXT | TEXT  |
* type: qq/uuid
* value: qq id/uuid
* */
public class AccountDBHelper {
    Connection Database = null;
    static AccountDBHelper instance = null;
    public static AccountDBHelper getInstance(){
        return instance;
    }
    public AccountDBHelper(){
        instance = this;
        Path dbPath = TianyuAccount.getInstance().getDataFolder().toPath().resolve("database.db");
        boolean dbExist = dbPath.toFile().exists();
        try{
            Class.forName("org.sqlite.JDBC");
            Database = DriverManager.getConnection("jdbc:sqlite:" + dbPath.toAbsolutePath());
            if (!dbExist){
                initDB();
            }
        }catch (ClassNotFoundException e){
            TianyuAccount.getInstance().error("SQLite JDBC not found: " + e.getMessage());
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
    }
    private void initDB(){
        try{
            Statement stmt = Database.createStatement();
            stmt.execute("CREATE TABLE qqbinder (uuid TEXT, username TEXT, type TEXT, value TEXT)");
            stmt.close();
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
    }
    public void close(){
        try{
            Database.close();
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
    }
    public BindDataObject queryOnlinePlayerBindData(Player player){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE uuid = ?");
            stmt.setString(1, player.getUniqueId().toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                BindDataObject rtn = new BindDataObject(
                        rs.getString("uuid"),
                        player.getName(),
                        BindDataObject.QQBindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
                //refresh the username
                if (!rtn.UserName.equals(player.getName())){
                    PreparedStatement updateStmt = Database.prepareStatement("UPDATE qqbinder SET username = ? WHERE uuid = ?");
                    updateStmt.setString(1, player.getName());
                    updateStmt.setString(2, player.getUniqueId().toString());
                    updateStmt.executeUpdate();
                    updateStmt.close();
                }
                return rtn;
            }else{
                PreparedStatement insertStmt = Database.prepareStatement("INSERT INTO qqbinder (uuid, username, type, value) VALUES (?, ?, ?, ?)");
                insertStmt.setString(1, player.getUniqueId().toString());
                insertStmt.setString(2, player.getName());
                insertStmt.setString(3, BindDataObject.QQBindType.Unknown.name());
                insertStmt.setString(4, "");
                insertStmt.executeUpdate();
                insertStmt.close();
                return new BindDataObject(player.getUniqueId().toString(), player.getName(), BindDataObject.QQBindType.Unknown, "");
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public BindDataObject queryOfflinePlayerBindDataWithName(String userName){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE username = ?");
            stmt.setString(1, userName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new BindDataObject(
                        rs.getString("uuid"),
                        userName,
                        BindDataObject.QQBindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public BindDataObject queryOfflinePlayerBindDataWithUUID(String uuid){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE uuid = ?");
            stmt.setString(1, uuid);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new BindDataObject(
                        uuid,
                        rs.getString("username"),
                        BindDataObject.QQBindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public BindDataObject queryOfflinePlayerBindDataWithQQ(String qq){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE type = 'QQ' and value = ?");
            stmt.setString(1, qq);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new BindDataObject(
                        rs.getString("uuid"),
                        rs.getString("username"),
                        BindDataObject.QQBindType.valueOf(rs.getString("type")),
                        qq
                );
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public List<BindDataObject> queryBurnedAccount(String mainAccountUUID){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE type = 'Burner' and value = ?");
            stmt.setString(1, mainAccountUUID);
            ResultSet rs = stmt.executeQuery();
            ArrayList<BindDataObject> rtn = new ArrayList<>();
            while(rs.next()){
                rtn.add(new BindDataObject(
                        rs.getString("uuid"),
                        rs.getString("username"),
                        BindDataObject.QQBindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                    )
                );
            }
            return rtn;
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return new ArrayList<>();
    }
    public boolean addData(BindDataObject data){
        try{
            // first check if the qq is already binded
            PreparedStatement checkStmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE type = 'QQ' and value = ?");
            checkStmt.setString(1, data.Data);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()){
                return false;
            }
            // second check Burner account limit
            if (data.Type.equals(BindDataObject.QQBindType.Burner)){
                PreparedStatement burnerStmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE type = 'Burner' and value = ?");
                burnerStmt.setString(1, data.Data);
                ResultSet burnerRs = burnerStmt.executeQuery();
                Player player = TianyuAccount.getInstance().getServer().getOfflinePlayer(UUID.fromString(data.Data)).getPlayer();
                if (burnerRs.getFetchSize()>=QBPermission.checkBurnerAccountLimit(player)){
                    return false;
                }
            }
            //check if uuid exists
            PreparedStatement uuidStmt = Database.prepareStatement("SELECT * FROM qqbinder WHERE uuid = ?");
            uuidStmt.setString(1, data.UUID);
            ResultSet uuidRs = uuidStmt.executeQuery();
            if (uuidRs.next()){
                PreparedStatement updateStmt = Database.prepareStatement("UPDATE qqbinder SET username = ?, type = ?, value = ? WHERE uuid = ?");
                updateStmt.setString(1, data.UserName);
                updateStmt.setString(2, data.Type.name());
                updateStmt.setString(3, data.Data);
                updateStmt.setString(4, data.UUID);
                updateStmt.executeUpdate();
                updateStmt.close();
            }else {
                PreparedStatement stmt = Database.prepareStatement("INSERT INTO qqbinder (uuid, username, type, value) VALUES (?, ?, ?, ?)");
                stmt.setString(1, data.UUID);
                stmt.setString(2, data.UserName);
                stmt.setString(3, data.Type.name());
                stmt.setString(4, data.Data);
                stmt.executeUpdate();
                stmt.close();
            }
            ConfigManager.getInstance().addPlayerBindCahce(TianyuAccount.getInstance().getServer().getOfflinePlayer(UUID.fromString(data.UUID)).getPlayer(), data);
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return true;
    }
}
