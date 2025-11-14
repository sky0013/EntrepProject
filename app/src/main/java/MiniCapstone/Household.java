package MiniCapstone;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Household implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum HouseholdStatus { OWNER, RENTER, RELATIVE }

    private final String householdId;
    private String headName;
    private String address;
    private HouseholdStatus status;
    private final ArrayList<Resident> residents = new ArrayList<>();

    // Incident / aid fields (detailed)
    private boolean isVictim;
    private String incidentType;          // predefined types or custom
    private LocalDateTime incidentTimestamp;
    private String incidentRemarks;

    // audit timestamps
    private LocalDateTime lastUpdated;
    private Role lastUpdatedBy;

    public Household(String householdId, String headName, String address, HouseholdStatus status) {
        this.householdId = householdId;
        this.headName = headName;
        this.address = address;
        this.status = status;
        this.isVictim = false;
        this.incidentType = "";
        this.incidentTimestamp = null;
        this.incidentRemarks = "";
        this.lastUpdated = LocalDateTime.now();
        this.lastUpdatedBy = null;
    }

    // getters / setters
    public String getHouseholdId() { return householdId; }
    public String getHeadName() { return headName; }
    public String getAddress() { return address; }
    public HouseholdStatus getStatus() { return status; }
    public List<Resident> getResidents() { return Collections.unmodifiableList(residents); }

    public boolean isVictim() { return isVictim; }
    public String getIncidentType() { return incidentType; }
    public LocalDateTime getIncidentTimestamp() { return incidentTimestamp; }
    public String getIncidentRemarks() { return incidentRemarks; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public Role getLastUpdatedBy() { return lastUpdatedBy; }

    public void setHeadName(String headName, Role updater) {
        this.headName = headName;
        touch(updater);
    }
    public void setAddress(String address, Role updater) {
        this.address = address;
        touch(updater);
    }
    public void setStatus(HouseholdStatus status, Role updater) {
        this.status = status;
        touch(updater);
    }

    public boolean addResident(Resident r, Role updater) {
        for (Resident ex : residents) {
            if (ex.getName().equalsIgnoreCase(r.getName())) return false;
        }
        boolean ok = residents.add(r);
        if (ok) touch(updater);
        return ok;
    }

    public boolean removeResidentById(String residentId, Role updater) {
        Resident toRemove = null;
        for (Resident r : residents) {
            if (r.getResidentId().equalsIgnoreCase(residentId)) {
                toRemove = r; break;
            }
        }
        if (toRemove != null) {
            residents.remove(toRemove);
            touch(updater);
            return true;
        }
        return false;
    }

    // incident tagging (any role allowed to tag victims, but updates recorded)
    public void tagIncident(boolean victim, String type, LocalDateTime ts, String remarks, Role updater) {
        this.isVictim = victim;
        this.incidentType = type == null ? "" : type;
        this.incidentTimestamp = ts;
        this.incidentRemarks = remarks == null ? "" : remarks;
        touch(updater);
    }

    private void touch(Role updater) {
        this.lastUpdated = LocalDateTime.now();
        this.lastUpdatedBy = updater;
    }

    private String fmtDate(LocalDateTime dt) {
        if (dt == null) return "N/A";
        return dt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Household [%s]\n Head: %s\n Address: %s\n Status: %s\n Members:",
                householdId, headName, address, status));
        if (residents.isEmpty()) sb.append("\n  (no members)");
        else for (Resident r : residents) sb.append("\n  - ").append(r.toString());

        sb.append("\nIncident/Victim: ").append(isVictim ? "YES" : "NO");
        if (isVictim) {
            sb.append("\n Incident Type: ").append(incidentType);
            sb.append("\n Incident Date: ").append(fmtDate(incidentTimestamp));
            sb.append("\n Remarks: ").append(incidentRemarks.isEmpty() ? "None" : incidentRemarks);
        }
        sb.append("\nLast Updated: ").append(fmtDate(lastUpdated));
        sb.append("\nUpdated By: ").append(lastUpdatedBy == null ? "N/A" : lastUpdatedBy);
        return sb.toString();
    }
}
