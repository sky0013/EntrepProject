package MiniCapstone;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuditLog {
    private static final String LOGFILE = "audit.log";
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void append(String action, Role role, String details) {
        String line = String.format("%s | %s | %s | %s%n",
                LocalDateTime.now().format(F),
                role == null ? "UNKNOWN" : role,
                action,
                details == null ? "" : details);
        try (FileWriter fw = new FileWriter(LOGFILE, true)) {
            fw.write(line);
        } catch (IOException e) {
            System.out.println("Warning: cannot write audit log: " + e.getMessage());
        }
    }
}
