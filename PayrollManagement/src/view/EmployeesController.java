package view;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import logic.CurrentMonth;
import logic.Employee;

public class EmployeesController {

    private String currentMonth = CurrentMonth.getCurrentMonth();

    @FXML
    private Label empID;

    @FXML
    private Label empNameENG;

    @FXML
    private Label empDepartment;

    @FXML
    private Label empJobTitle;

    @FXML
    private Label empNationality;

    @FXML
    private Label empAbsenceDays;

    @FXML
    private Label empBasicSalary;

    @FXML
    private Label empAllowance;

    @FXML
    private Label empAbsencePenalty;

    @FXML
    private Label empInsurance;

    @FXML
    private Label empIncomeTax;

    @FXML
    private Label empGrossSalary;

    @FXML
    private Label empTotalDeduction;

    @FXML
    private Label empTotalSalary;

    @FXML
    private Label empNetIncome;

    @FXML
    private Label empPayrollCurrency;

    @FXML
    private Label empPayrollMonth;

    private Employee employee;
    private MainUIController mainController;
    
    public void setEmployee(Employee emp){
        this.employee = emp;
        empID.setText(String.valueOf(emp.getID()));
        empNameENG.setText(emp.getNameENG());
        empDepartment.setText(emp.getDepartment());
        empJobTitle.setText(emp.getJobTitle());
        empNationality.setText(emp.getNationality());
        empAbsenceDays.setText(String.valueOf(emp.getAbsenceDays()));
        empBasicSalary.setText(String.format("%.2f", emp.getBasicSalary()));
        empAllowance.setText(String.format("%.2f", emp.getAllowance()));
        empAbsencePenalty.setText(String.format("%.2f", emp.getAbsencePenalty()));
        empInsurance.setText(String.format("%.2f", emp.getInsurance()));
        empIncomeTax.setText(String.format("%.2f", emp.getIncomeTax()));
        empGrossSalary.setText(String.format("%.2f", emp.getGrossSalary()));
        empTotalDeduction.setText(String.format("%.2f", emp.getTotalDeduction()));
        empTotalSalary.setText(String.format("%.2f", emp.getTotalSalary()));
        empNetIncome.setText(String.format("%.2f", emp.getNetIncome()));
        empPayrollCurrency.setText(emp.getPayrollCurrency());
        empPayrollMonth.setText(String.valueOf(emp.getPayrollMonth()));

        setupDoubleClickEditing(emp, currentMonth);
    }

    public void setMainController(MainUIController mainController) {
        this.mainController = mainController;
    }

    private void setupDoubleClickEditing(Employee emp, String currentMonth) {
        if(emp.getPayrollMonth()!=null && emp.getPayrollMonth().equals(currentMonth)){
            setupEditableLabel(empDepartment, "Department");
            setupEditableLabel(empNameENG, "Name (ENG)");
            setupEditableLabel(empJobTitle, "Job Title");
            setupEditableLabel(empNationality, "Nationality");
            setupEditableLabel(empAbsenceDays, "Absence Days");
            setupEditableLabel(empBasicSalary, "Basic Salary");
            setupEditableLabel(empAllowance, "Allowance");
            setupEditableLabel(empPayrollCurrency, "Payroll Currency");
        }
    }

    private void setupEditableLabel(Label label, String fieldType) {
        label.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && mainController.getSelectedEmployee() == this.employee) {
                if(fieldType.equals("Absence Days")){
                    mainController.showAbsenceDaysPopup(employee);
                }
                else{
                    startInlineEditing(label, fieldType);
                }
            }
        });
    }

    private void startInlineEditing(Label label, String fieldType) {
        // Create a text field with the current value
        TextField textField = new TextField(label.getText());
        textField.setPrefWidth(label.getWidth());
        textField.setPrefHeight(label.getHeight());
        textField.setStyle(label.getStyle());
        
        // Get the parent container (should be HBox in your case)
        if (!(label.getParent() instanceof javafx.scene.layout.HBox)) {
            System.err.println("Expected HBox parent for inline editing");
            return;
        }
        
        javafx.scene.layout.HBox parentHBox = (javafx.scene.layout.HBox) label.getParent();
        int labelIndex = parentHBox.getChildren().indexOf(label);
        
        // Replace label with text field temporarily
        parentHBox.getChildren().set(labelIndex, textField);
        
        textField.requestFocus();
        textField.selectAll();
        
        // Handle saving the edit
        Runnable saveEdit = () -> {
            String newValue = textField.getText().trim();
            if (!newValue.isEmpty() && !newValue.equals(label.getText())) {
                label.setText(newValue);
                
                // save changes
                if (mainController != null) {

                    System.out.println("Editing " + fieldType + " for employee ID: " + 
                                    employee.getID() + " to: " + newValue);
                    mainController.handleEditEmployee(employee.getID(), fieldType, newValue);
                }
            }
            
            // Restore the label
            parentHBox.getChildren().set(labelIndex, label);
        };
        
        // Save on Enter or focus loss
        textField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                saveEdit.run();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                // Cancel editing - restore original label
                parentHBox.getChildren().set(labelIndex, label);
            }
        });
        
        textField.focusedProperty().addListener((observable, oldValue, newVal) -> {
            if (!newVal) {
                saveEdit.run();
            }
        });
    }
}
