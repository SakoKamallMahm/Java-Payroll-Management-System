package view;

import java.time.format.DateTimeFormatter;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import logic.AuditLog;

public class AuditLogsController {

    @FXML
    private Label username;

    @FXML
    private Label action;

    @FXML
    private Label tableName;

    @FXML
    private Label rowId;

    @FXML
    private Label field;

    @FXML
    private Label oldValue;

    @FXML
    private Label newValue;

    @FXML
    private Label timestamp;

    @FXML
    private HBox rowContainer;

    private AuditLog auditLog;
    
    public void setAuditLog(AuditLog log){
        this.auditLog = log;
        
        username.setText(log.getUsername() != null ? log.getUsername() : "N/A");
        action.setText(log.getAction() != null ? log.getAction() : "N/A");
        tableName.setText(log.getTableName() != null ? log.getTableName() : "N/A");
        rowId.setText(String.valueOf(log.getRowId()));
        field.setText(log.getField() != null ? log.getField() : "N/A");
        oldValue.setText(log.getOldValue() != null ? log.getOldValue() : "N/A");
        newValue.setText(log.getNewValue() != null ? log.getNewValue() : "N/A");
        
        if (log.getTimestamp() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            timestamp.setText(log.getTimestamp().toLocalDateTime().format(formatter));
        } else {
            timestamp.setText("N/A");
        }
    }

    public AuditLog getAuditLog() {
        return auditLog;
    }
}