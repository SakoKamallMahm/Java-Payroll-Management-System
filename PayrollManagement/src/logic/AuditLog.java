package logic;

import java.sql.Timestamp;

public class AuditLog {
    
    private String username;
    private String action;
    private String tableName;
    private int rowId;
    private String field;
    private String oldValue;
    private String newValue;
    private Timestamp timestamp;

    public AuditLog(String username, String action, String tableName, int rowId, String field, String oldValue, String newValue, Timestamp timestamp){
        setUsername(username);
        setAction(action);
        setTableName(tableName);
        setRowId(rowId);
        setField(field);
        setOldValue(oldValue);
        setNewValue(newValue);
        setTimestamp(timestamp);
    }

    public void setUsername(String username){
        this.username = username;
    }
    
    public String getUsername(){
        return username;
    }

    public void setAction(String action){
        this.action = action;
    }

    public String getAction(){
        return action;
    }

    public void setTableName(String tableName){
        this.tableName = tableName;
    }

    public String getTableName(){
        return tableName;
    }

    public void setRowId(int rowId){
        this.rowId = rowId;
    }

    public int getRowId(){
        return rowId;
    }

    public void setField(String field){
        this.field = field;
    }

    public String getField(){
        return field;
    }

    public void setOldValue(String oldValue){
        this.oldValue = oldValue;
    }

    public String getOldValue(){
        return oldValue;
    }

    public void setNewValue(String newValue){
        this.newValue = newValue;
    }

    public String getNewValue(){
        return newValue;
    }

    public void setTimestamp(Timestamp timestamp){
        this.timestamp = timestamp;
    }

    public Timestamp getTimestamp(){
        return timestamp;
    }

}