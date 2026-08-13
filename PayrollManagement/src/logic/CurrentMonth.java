package logic;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CurrentMonth {
    public static String getCurrentMonth() {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }
}
