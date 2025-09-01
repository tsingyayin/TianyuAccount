package cn.yxgeneral.weavestudio.tianyuaccount;

import org.bukkit.entity.Player;

import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import cn.yxgeneral.weavestudio.tianyuaccount.model.TACBindData;
/*
* TACDatabase
* | uuid | username | type | value |
* |------|----------|------|-------|
* | TEXT | TEXT     | TEXT | TEXT  |
* type: qq/uuid
* value: qq id/uuid
* */
public class TACDatabase {
    Connection Database = null;
    static TACDatabase instance = null;
    public static TACDatabase getInstance(){
        return instance;
    }
    public TACDatabase(){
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
            stmt.execute("CREATE TABLE bind_data (uuid TEXT, username TEXT, type TEXT, value TEXT)");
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
    public TACBindData queryOnlinePlayerBindData(Player player){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE uuid = ?");
            stmt.setString(1, player.getUniqueId().toString());
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                TACBindData rtn = new TACBindData(
                        rs.getString("uuid"),
                        rs.getString("username"),
                        TACBindData.BindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
                //refresh the username
                if (!rtn.UserName.equals(player.getName())){
                    PreparedStatement updateStmt = Database.prepareStatement("UPDATE bind_data SET username = ? WHERE uuid = ?");
                    updateStmt.setString(1, player.getName());
                    updateStmt.setString(2, player.getUniqueId().toString());
                    updateStmt.executeUpdate();
                    updateStmt.close();
                    TianyuAccount.warning("Player name changed for " + rtn.UserName + " to " + player.getName());
                    rtn.UserName = player.getName();
                }
                return rtn;
            }else{
                PreparedStatement insertStmt = Database.prepareStatement("INSERT INTO bind_data (uuid, username, type, value) VALUES (?, ?, ?, ?)");
                insertStmt.setString(1, player.getUniqueId().toString());
                insertStmt.setString(2, player.getName());
                insertStmt.setString(3, TACBindData.BindType.Unknown.name());
                insertStmt.setString(4, "");
                insertStmt.executeUpdate();
                insertStmt.close();
                return new TACBindData(player.getUniqueId().toString(), player.getName(), TACBindData.BindType.Unknown, "");
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public TACBindData queryOfflinePlayerBindDataWithName(String userName){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE username = ?");
            stmt.setString(1, userName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new TACBindData(
                        rs.getString("uuid"),
                        userName,
                        TACBindData.BindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
            }else{
                String lowerCaseName = userName.toLowerCase();
                stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE username = ?");
                stmt.setString(1, lowerCaseName);
                rs = stmt.executeQuery();
                if (rs.next()){
                    return new TACBindData(
                            rs.getString("uuid"),
                            userName,
                            TACBindData.BindType.valueOf(rs.getString("type")),
                            rs.getString("value")
                    );
                }
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public TACBindData queryOfflinePlayerBindDataWithUUID(String uuid){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE uuid = ?");
            stmt.setString(1, uuid);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new TACBindData(
                        uuid,
                        rs.getString("username"),
                        TACBindData.BindType.valueOf(rs.getString("type")),
                        rs.getString("value")
                );
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public TACBindData queryOfflinePlayerBindDataWithQQ(String qq){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE type = 'QQ' and value = ?");
            stmt.setString(1, qq);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()){
                return new TACBindData(
                        rs.getString("uuid"),
                        rs.getString("username"),
                        TACBindData.BindType.valueOf(rs.getString("type")),
                        qq
                );
            }
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
        }
        return null;
    }
    public List<TACBindData> queryBurnedAccount(String mainAccountUUID){
        try{
            PreparedStatement stmt = Database.prepareStatement("SELECT * FROM bind_data WHERE type = 'Burner' and value = ?");
            stmt.setString(1, mainAccountUUID);
            ResultSet rs = stmt.executeQuery();
            ArrayList<TACBindData> rtn = new ArrayList<>();
            while(rs.next()){
                rtn.add(new TACBindData(
                        rs.getString("uuid"),
                        rs.getString("username"),
                        TACBindData.BindType.valueOf(rs.getString("type")),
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
    public boolean addData(TACBindData data){
        try{
            // first check if the qq is already binded
            PreparedStatement checkStmt = Database.prepareStatement("SELECT * FROM bind_data WHERE type = 'QQ' and value = ?");
            checkStmt.setString(1, data.Data);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()){
                return false;
            }
            // second check Burner account limit
            if (data.Type.equals(TACBindData.BindType.Burner)){
                PreparedStatement burnerStmt = Database.prepareStatement("SELECT COUNT(*) FROM bind_data WHERE type = 'Burner' and value = ?");
                burnerStmt.setString(1, data.Data);
                ResultSet burnerRs = burnerStmt.executeQuery();
                int burnerCount = burnerRs.getInt(1);
                Player player = TianyuAccount.getInstance().getServer().getOfflinePlayer(UUID.fromString(data.Data)).getPlayer();
                TianyuAccount.info("Burner account count: " + burnerCount);
                TianyuAccount.info("Burner account limit: " + TACPermission.checkBurnerAccountLimit(player));
                if (burnerCount>= TACPermission.checkBurnerAccountLimit(player)){
                    return false;
                }
            }
            //check if uuid exists
            PreparedStatement uuidStmt = Database.prepareStatement("SELECT * FROM bind_data WHERE uuid = ?");
            uuidStmt.setString(1, data.UUID);
            ResultSet uuidRs = uuidStmt.executeQuery();
            if (uuidRs.next()){
                PreparedStatement updateStmt = Database.prepareStatement("UPDATE bind_data SET username = ?, type = ?, value = ? WHERE uuid = ?");
                updateStmt.setString(1, data.UserName);
                updateStmt.setString(2, data.Type.name());
                updateStmt.setString(3, data.Data);
                updateStmt.setString(4, data.UUID);
                updateStmt.executeUpdate();
                updateStmt.close();
            }else {
                PreparedStatement stmt = Database.prepareStatement("INSERT INTO bind_data (uuid, username, type, value) VALUES (?, ?, ?, ?)");
                stmt.setString(1, data.UUID);
                stmt.setString(2, data.UserName);
                stmt.setString(3, data.Type.name());
                stmt.setString(4, data.Data);
                stmt.executeUpdate();
                stmt.close();
            }
            TACConfigManager.getInstance().addPlayerBindCache(TianyuAccount.getInstance().getServer().getOfflinePlayer(UUID.fromString(data.UUID)).getPlayer(), data);
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
            return false;
        }
        return true;
    }
    public boolean removeDataByQQ(String qq){
        try{
            //update bind data to Unknown
            PreparedStatement stmt = Database.prepareStatement("UPDATE bind_data SET type = 'Unknown', value = '' WHERE type = 'QQ' and value = ?");
            stmt.setString(1, qq);
            stmt.executeUpdate();
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
            return false;
        }
        return true;
    }
    public boolean removeDataByName(String name){
        try{
            //update bind data to Unknown
            PreparedStatement stmt = Database.prepareStatement("UPDATE bind_data SET type = 'Unknown', value = '' WHERE username = ?");
            stmt.setString(1, name);
            stmt.executeUpdate();
        }catch (SQLException e){
            TianyuAccount.getInstance().error("SQLite error: " + e.getMessage());
            return false;
        }
        return true;
    }
}
