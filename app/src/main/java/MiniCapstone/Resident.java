package MiniCapstone;

import java.io.Serializable;

public class Resident implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String residentId;
    private String name;
    private String contactNo;

    public Resident(String residentId, String name, String contactNo) {
        this.residentId = residentId;
        this.name = name;
        this.contactNo = contactNo == null ? "" : contactNo;
    }

    public String getResidentId() { return residentId; }
    public String getName() { return name; }
    public String getContactNo() { return contactNo; }

    @Override
    public String toString() {
        return String.format("[%s] %s%s", residentId, name, contactNo.isEmpty() ? "" : " (Contact: " + contactNo + ")");
    }
}
