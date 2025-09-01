package cn.yxgeneral.weavestudio.tianyuaccount.model;

public class TACBindData {
    public enum BindType {  //IMPORTANT: DO NOT modify the name of the enum, as it is used in database text storage.
        Unknown,
        QQ,
        Burner,
    }
    public String UUID;
    public String UserName;
    public BindType Type;
    public String Data;
    public TACBindData(String UUID, String UserName, BindType Type, String Data){
        this.UUID = UUID;
        this.UserName = UserName;
        this.Type = Type;
        this.Data = Data;
    }
}
