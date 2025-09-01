package cn.yxgeneral.weavestudio.tianyuaccount.model;

public class BindDataObject {
    public enum QQBindType{
        Unknown,
        QQ,
        Burner,
    }
    public String UUID;
    public String UserName;
    public QQBindType Type;
    public String Data;
    public BindDataObject(String UUID, String UserName, QQBindType Type, String Data){
        this.UUID = UUID;
        this.UserName = UserName;
        this.Type = Type;
        this.Data = Data;
    }
}
