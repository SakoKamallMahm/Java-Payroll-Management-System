@echo off
set PATH=%CD%\lib;%PATH%
java --module-path "lib" --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -jar PayrollManagement.jar
pause