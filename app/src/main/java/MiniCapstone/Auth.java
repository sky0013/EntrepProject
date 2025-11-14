package MiniCapstone;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Auth implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<Role, String> passwordMap = new HashMap<>();

    public Auth() {
        // Default passwords - palitan mo kung gusto
        passwordMap.put(Role.CHAIRMAN, "chairman123");
        passwordMap.put(Role.SECRETARY, "secretary123");
        passwordMap.put(Role.KAGAWAD, "kagawad123");
    }

    public boolean authenticate(Role role, String password) {
        String pw = passwordMap.get(role);
        return pw != null && pw.equals(password);
    }

    public void setPassword(Role role, String newPassword) {
        if (newPassword != null && !newPassword.trim().isEmpty())
            passwordMap.put(role, newPassword);
    }

    public String getPassword(Role role) {
        return passwordMap.get(role);
    }
}
