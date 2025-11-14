package MiniCapstone;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DisasterAidSystem implements Serializable {
    private static final long serialVersionUID = 10L;

    private ArrayList<Household> households = new ArrayList<>();
    private int houseCounter = 0;
    private int residentCounter = 0;
    private Auth auth = new Auth();

    // transient (not serialized)
    private transient Scanner sc = new Scanner(System.in);
    private transient Role currentRole = null;

    // Predefined incident types
    private final String[] INCIDENT_TYPES = {"Fire", "Flood", "Earthquake", "Typhoon", "Demolition", "Others"};

    // --- ID generators ---
    private String nextHouseId() { houseCounter++; return String.format("H%04d", houseCounter); }
    private String nextResidentId() { residentCounter++; return String.format("R%05d", residentCounter); }

    // --- run loop ---
    public void run() {
        loadOnStartIfExists();
        while (true) {
            if (!login()) continue;
            boolean logout = false;
            while (!logout) {
                printMenuByRole();
                int choice = readInt("Enter choice: ");
                switch (choice) {
                    case 1: addHousehold(); break;
                    case 2: addResidentToHousehold(); break;
                    case 3: updateHousehold(); break;
                    case 4: searchMenu(); break;
                    case 5:
                        if (canViewMasterlist()) displayAllHouseholds();
                        else System.out.println("ACCESS DENIED: Master List is confidential.");
                        break;
                    case 6: displayEligibleHouseholds(); break;
                    case 7: saveToFilePrompt(); break;
                    case 8: loadFromFilePrompt(); break;
                    case 9: changePasswordsMenu(); break;
                    case 10: logout = true; currentRole = null; System.out.println("Logged out."); break;
                    case 0: saveOnExitPrompt(); return;
                    default: System.out.println("Invalid choice."); break;
                }
            }
        }
    }

    // --- login ---
    private boolean login() {
        System.out.println("\n=== Login (Role + Password) ===");
        System.out.println("Roles: 1=Chairman 2=Secretary 3=Kagawad  (0 to quit)");
        int r = -1;
        while (r < 0 || r > 3) r = readInt("Select role number: ");
        if (r == 0) { System.out.println("Exiting program."); System.exit(0); }
        currentRole = r == 1 ? Role.CHAIRMAN : r == 2 ? Role.SECRETARY : Role.KAGAWAD;
        String pw = readLine("Enter password for " + currentRole + ": ");
        if (auth.authenticate(currentRole, pw)) {
            System.out.println("Login successful as " + currentRole);
            AuditLog.append("LOGIN", currentRole, "Successful login");
            return true;
        } else {
            System.out.println("Login failed. Wrong password.");
            AuditLog.append("LOGIN_FAIL", currentRole, "Failed attempt");
            return false;
        }
    }

    private boolean canViewMasterlist() {
        return currentRole == Role.CHAIRMAN || currentRole == Role.SECRETARY;
    }

    // --- role-based menu ---
    private void printMenuByRole() {
        System.out.println("\n--- Menu (Role: " + currentRole + ") ---");
        System.out.println("1. Add new Head of Family (household)");
        System.out.println("2. Add resident to household");
        System.out.println("3. Update household info / disaster status");
        System.out.println("4. Search household (name/address/member/contact)");
        if (canViewMasterlist()) System.out.println("5. Display all households (Master List)");
        else System.out.println("5. Display all households (ACCESS DENIED)");
        System.out.println("6. Display households eligible for disaster aid");
        System.out.println("7. Save data to file");
        System.out.println("8. Load data from file (replace current)");
        System.out.println("9. Change role passwords (Chairman/Secretary only)");
        System.out.println("10. Logout (switch role)");
        System.out.println("0. Exit");
    }

    // --- operations ---
    private void addHousehold() {
        System.out.println("\n--- Add New Household ---");
        String head = readNonEmptyLine("Head of Family name: ");
        String address = readNonEmptyLine("Address: ");

        // duplicate check (same head & address)
        for (Household h : households) {
            if (h.getHeadName().equalsIgnoreCase(head) && h.getAddress().equalsIgnoreCase(address)) {
                System.out.println("Duplicate household detected. Aborting add.");
                return;
            }
        }

        System.out.println("Select household status: 1=OWNER 2=RENTER 3=RELATIVE");
        int s = -1; while (s < 1 || s > 3) s = readInt("Choice: ");
        Household.HouseholdStatus status = s == 1 ? Household.HouseholdStatus.OWNER : s == 2 ? Household.HouseholdStatus.RENTER : Household.HouseholdStatus.RELATIVE;

        String hid = nextHouseId();
        Household hh = new Household(hid, head, address, status);
        households.add(hh);
        System.out.println("Household added with ID: " + hid);
        AuditLog.append("ADD_HOUSEHOLD", currentRole, hid + " | " + head + " | " + address);
    }

    private void addResidentToHousehold() {
        System.out.println("\n--- Add Resident to Household ---");
        Household h = promptFindHousehold();
        if (h == null) return;
        String name = readNonEmptyLine("Resident name: ");
        String contact = readLine("Contact no. (optional): ");
        Resident r = new Resident(nextResidentId(), name, contact);
        boolean ok = h.addResident(r, currentRole);
        if (!ok) System.out.println("Resident with same name already exists in this household.");
        else {
            System.out.println("Resident added. ID: " + r.getResidentId());
            AuditLog.append("ADD_RESIDENT", currentRole, h.getHouseholdId() + " | " + r.getResidentId() + " | " + name);
        }
    }

    private void updateHousehold() {
        System.out.println("\n--- Update Household ---");
        Household h = promptFindHousehold();
        if (h == null) return;

        // present options but restrict sensitive edits for Kagawad
        System.out.println("Selected: " + h.getHouseholdId() + " | Head: " + h.getHeadName() + " | Address: " + h.getAddress());
        System.out.println("What do you want to update?");
        System.out.println("1. Head name (Chairman/Secretary only)");
        System.out.println("2. Address (Chairman/Secretary only)");
        System.out.println("3. Household status (Owner/Renter/Relative)");
        System.out.println("4. Tag/Update incident (victim, type, remarks)");
        System.out.println("5. Remove a resident");
        System.out.println("6. Update resident contact");
        int ch = readInt("Choice: ");

        switch (ch) {
            case 1:
                if (currentRole == Role.KAGAWAD) { System.out.println("ACCESS DENIED: Cannot edit head name."); return; }
                String newHead = readNonEmptyLine("New head name: ");
                h.setHeadName(newHead, currentRole);
                System.out.println("Head name updated.");
                AuditLog.append("UPDATE_HEAD", currentRole, h.getHouseholdId() + " | " + newHead);
                break;
            case 2:
                if (currentRole == Role.KAGAWAD) { System.out.println("ACCESS DENIED: Cannot edit address."); return; }
                String newAddr = readNonEmptyLine("New address: ");
                h.setAddress(newAddr, currentRole);
                System.out.println("Address updated.");
                AuditLog.append("UPDATE_ADDRESS", currentRole, h.getHouseholdId() + " | " + newAddr);
                break;
            case 3:
                System.out.println("Select new status: 1=OWNER 2=RENTER 3=RELATIVE");
                int s = readInt("Choice: ");
                if (s >= 1 && s <= 3) {
                    Household.HouseholdStatus status = s == 1 ? Household.HouseholdStatus.OWNER : s == 2 ? Household.HouseholdStatus.RENTER : Household.HouseholdStatus.RELATIVE;
                    h.setStatus(status, currentRole);
                    System.out.println("Status updated.");
                    AuditLog.append("UPDATE_STATUS", currentRole, h.getHouseholdId() + " | " + status);
                } else System.out.println("Invalid choice.");
                break;
            case 4:
                System.out.println("Tagging incident/victim for household. Enter details:");
                boolean victim = readBoolean("Is victim? (y/n): ");
                int itype = selectIncidentType();
                String incidentType = itype == INCIDENT_TYPES.length - 1 ? readNonEmptyLine("Enter custom incident type: ") : INCIDENT_TYPES[itype];
                String remarks = readLine("Remarks (optional): ");
                LocalDateTime ts = LocalDateTime.now();
                h.tagIncident(victim, incidentType, ts, remarks, currentRole);
                System.out.println("Incident info updated.");
                AuditLog.append("TAG_INCIDENT", currentRole, h.getHouseholdId() + " | victim=" + victim + " | type=" + incidentType);
                break;
            case 5:
                removeResidentFromHousehold(h);
                break;
            case 6:
                updateResidentContact(h);
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private int selectIncidentType() {
        System.out.println("Select incident type:");
        for (int i = 0; i < INCIDENT_TYPES.length; i++) System.out.println((i+1) + ". " + INCIDENT_TYPES[i]);
        int sel = -1;
        while (sel < 1 || sel > INCIDENT_TYPES.length) sel = readInt("Choice: ");
        return sel - 1;
    }

    private void removeResidentFromHousehold(Household h) {
        if (h.getResidents().isEmpty()) { System.out.println("No residents to remove."); return; }
        System.out.println("Residents:");
        for (Resident r : h.getResidents()) System.out.println(" - " + r.getResidentId() + " : " + r.getName());
        String rid = readNonEmptyLine("Enter Resident ID to remove: ");
        boolean removed = h.removeResidentById(rid, currentRole);
        if (removed) {
            System.out.println("Resident removed.");
            AuditLog.append("REMOVE_RESIDENT", currentRole, h.getHouseholdId() + " | " + rid);
        } else System.out.println("Resident not found.");
    }

    private void updateResidentContact(Household h) {
        if (h.getResidents().isEmpty()) { System.out.println("No residents."); return; }
        System.out.println("Residents:");
        for (Resident r : h.getResidents()) System.out.println(" - " + r.getResidentId() + " : " + r.getName() + " (" + r.getContactNo() + ")");
        String rid = readNonEmptyLine("Enter Resident ID to update contact: ");
        Resident found = null;
        for (Resident r : h.getResidents()) if (r.getResidentId().equalsIgnoreCase(rid)) { found = r; break; }
        if (found == null) { System.out.println("Resident not found."); return; }
        String newContact = readLine("Enter new contact (empty to clear): ");
        // using reflection not needed; Resident fields are private without setters, so we'll remove and re-add updated Resident
        Household temp = h; // alias
        List<Resident> list = new ArrayList<>(temp.getResidents());
        Resident updated = new Resident(found.getResidentId(), found.getName(), newContact);
        // replace in internal list via remove then add using removeResidentById and addResident
        boolean removed = temp.removeResidentById(found.getResidentId(), currentRole);
        if (removed) {
            temp.addResident(updated, currentRole);
            System.out.println("Contact updated.");
            AuditLog.append("UPDATE_CONTACT", currentRole, h.getHouseholdId() + " | " + found.getResidentId() + " | " + newContact);
        } else System.out.println("Failed to update contact.");
    }

    // --- search menu (multiple search types) ---
    private void searchMenu() {
        System.out.println("\n--- Search ---");
        System.out.println("1. Search by Head of Family Name");
        System.out.println("2. Search by Address");
        System.out.println("3. Search by Family Member Name");
        System.out.println("4. Search by Contact Number");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                String head = readNonEmptyLine("Enter head name (partial ok): ");
                searchByHeadName(head); break;
            case 2:
                String addr = readNonEmptyLine("Enter address (partial ok): ");
                searchByAddress(addr); break;
            case 3:
                String member = readNonEmptyLine("Enter family member name (partial ok): ");
                searchByMemberName(member); break;
            case 4:
                String contact = readNonEmptyLine("Enter contact number (partial ok): ");
                searchByContact(contact); break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void searchByHeadName(String headPartial) {
        boolean any = false;
        for (Household h : households) {
            if (h.getHeadName().toLowerCase().contains(headPartial.toLowerCase())) {
                if (!canViewMasterlist()) printLimitedHousehold(h);
                else System.out.println(h);
                System.out.println("-------------------------------------------------");
                any = true;
            }
        }
        if (!any) System.out.println("No results.");
    }

    private void searchByAddress(String addrPartial) {
        boolean any = false;
        for (Household h : households) {
            if (h.getAddress().toLowerCase().contains(addrPartial.toLowerCase())) {
                if (!canViewMasterlist()) printLimitedHousehold(h);
                else System.out.println(h);
                System.out.println("-------------------------------------------------");
                any = true;
            }
        }
        if (!any) System.out.println("No results.");
    }

    private void searchByMemberName(String memberPartial) {
        boolean any = false;
        for (Household h : households) {
            for (Resident r : h.getResidents()) {
                if (r.getName().toLowerCase().contains(memberPartial.toLowerCase())) {
                    // if Kagawad, still allow finding but limit identity details (we'll show household ID and incident status only)
                    if (!canViewMasterlist()) printLimitedHousehold(h);
                    else System.out.println(h);
                    System.out.println("-------------------------------------------------");
                    any = true;
                    break;
                }
            }
        }
        if (!any) System.out.println("No results.");
    }

    private void searchByContact(String contactPartial) {
        boolean any = false;
        for (Household h : households) {
            for (Resident r : h.getResidents()) {
                if (r.getContactNo().toLowerCase().contains(contactPartial.toLowerCase())) {
                    if (!canViewMasterlist()) printLimitedHousehold(h);
                    else System.out.println(h);
                    System.out.println("-------------------------------------------------");
                    any = true;
                    break;
                }
            }
        }
        if (!any) System.out.println("No results.");
    }

    // display limited view for Kagawad (to protect identity privacy)
    private void printLimitedHousehold(Household h) {
        System.out.println("Household [" + h.getHouseholdId() + "]");
        System.out.println(" Incident/Victim: " + (h.isVictim() ? "YES" : "NO"));
        System.out.println(" Incident Type: " + (h.getIncidentType().isEmpty() ? "N/A" : h.getIncidentType()));
        System.out.println(" Last Updated: " + (h.getLastUpdated() == null ? "N/A" : h.getLastUpdated()));
    }

    private void displayAllHouseholds() {
        System.out.println("\n--- All Households (Master List) ---");
        if (households.isEmpty()) { System.out.println("(none)"); return; }
        for (Household h : households) {
            System.out.println(h);
            System.out.println("-----------------------------------------------------");
        }
    }

    private void displayEligibleHouseholds() {
        System.out.println("\n--- Households Eligible for Disaster Aid ---");
        boolean any = false;
        for (Household h : households) {
            if (h.isVictim()) {
                System.out.println(h);
                System.out.println("-----------------------------------------------------");
                any = true;
            }
        }
        if (!any) System.out.println("No eligible households found.");
    }

    // --- save / load ---
    private void saveToFilePrompt() {
        String file = readNonEmptyLine("Enter filename to save (e.g. data.dat): ");
        saveToFile(file);
    }

    private void loadFromFilePrompt() {
        String file = readNonEmptyLine("Enter filename to load (e.g. data.dat): ");
        loadFromFile(file);
    }

    private void saveOnExitPrompt() {
        String ans = readLine("Save data before exiting? (y/n): ");
        if (ans.equalsIgnoreCase("y") || ans.equalsIgnoreCase("yes")) {
            saveToFile("data.dat");
        }
        System.out.println("Exiting program. Goodbye.");
        AuditLog.append("EXIT", currentRole, "Program exited");
    }

    private void saveToFile(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
            System.out.println("Data saved to " + filename);
            AuditLog.append("SAVE", currentRole, "Saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private void loadFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            Object obj = ois.readObject();
            if (obj instanceof DisasterAidSystem) {
                DisasterAidSystem loaded = (DisasterAidSystem) obj;
                this.households = loaded.households;
                this.houseCounter = loaded.houseCounter;
                this.residentCounter = loaded.residentCounter;
                this.auth = loaded.auth;
                System.out.println("Data loaded from " + filename + ". Households: " + households.size());
                AuditLog.append("LOAD", currentRole, "Loaded from " + filename);
            } else System.out.println("File did not contain expected data.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    private void loadOnStartIfExists() {
        File f = new File("data.dat");
        if (f.exists()) {
            System.out.println("Found data.dat - loading automatically...");
            loadFromFile("data.dat");
        }
    }

    // change Chairman/Secretary passwords
    private void changePasswordsMenu() {
        if (currentRole != Role.CHAIRMAN && currentRole != Role.SECRETARY) {
            System.out.println("ACCESS DENIED: Only Chairman or Secretary can change passwords.");
            return;
        }
        System.out.println("--- Change Passwords ---");
        System.out.println("1. Change Chairman password");
        System.out.println("2. Change Secretary password");
        System.out.println("3. Change Kagawad password");
        int c = readInt("Choice: ");
        switch (c) {
            case 1:
                String p1 = readNonEmptyLine("Enter new password for Chairman: ");
                auth.setPassword(Role.CHAIRMAN, p1);
                System.out.println("Chairman password updated.");
                AuditLog.append("PW_CHANGE", currentRole, "Chairman pw changed");
                break;
            case 2:
                String p2 = readNonEmptyLine("Enter new password for Secretary: ");
                auth.setPassword(Role.SECRETARY, p2);
                System.out.println("Secretary password updated.");
                AuditLog.append("PW_CHANGE", currentRole, "Secretary pw changed");
                break;
            case 3:
                String p3 = readNonEmptyLine("Enter new password for Kagawad: ");
                auth.setPassword(Role.KAGAWAD, p3);
                System.out.println("Kagawad password updated.");
                AuditLog.append("PW_CHANGE", currentRole, "Kagawad pw changed");
                break;
            default:
                System.out.println("Invalid choice.");
        }
    }

    // --- find household helpers ---
    private Household findHouseholdById(String id) {
        for (Household h : households) if (h.getHouseholdId().equalsIgnoreCase(id)) return h;
        return null;
    }

    private Household findHouseholdByAddressPartial(String addrPartial) {
        for (Household h : households) if (h.getAddress().toLowerCase().contains(addrPartial.toLowerCase())) return h;
        return null;
    }

    private Household findHouseholdByHeadPartial(String headPartial) {
        for (Household h : households) if (h.getHeadName().toLowerCase().contains(headPartial.toLowerCase())) return h;
        return null;
    }

    private Household promptFindHousehold() {
        System.out.println("Find household by: 1=ID  2=Address search  3=Head name search");
        int c = readInt("Choice: ");
        Household h = null;
        switch (c) {
            case 1:
                String id = readNonEmptyLine("Enter household ID: ");
                h = findHouseholdById(id); break;
            case 2:
                String addr = readNonEmptyLine("Enter address (partial ok): ");
                h = findHouseholdByAddressPartial(addr); break;
            case 3:
                String head = readNonEmptyLine("Enter head name (partial ok): ");
                h = findHouseholdByHeadPartial(head); break;
            default:
                System.out.println("Invalid choice."); return null;
        }
        if (h == null) System.out.println("Household not found.");
        return h;
    }

    // --- console helpers ---
    private String readLine(String prompt) {
        System.out.print(prompt);
        try { return sc.nextLine(); } catch (Exception e) { return ""; }
    }
    private String readNonEmptyLine(String prompt) {
        String s = "";
        while (s.trim().isEmpty()) s = readLine(prompt);
        return s.trim();
    }
    private int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { System.out.println("Please enter a valid number."); }
        }
    }
    private boolean readBoolean(String prompt) {
        while (true) {
            String s = readLine(prompt);
            if (s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes") || s.equalsIgnoreCase("t") || s.equalsIgnoreCase("true")) return true;
            if (s.equalsIgnoreCase("n") || s.equalsIgnoreCase("no") || s.equalsIgnoreCase("f") || s.equalsIgnoreCase("false")) return false;
            System.out.println("Enter y/n.");
        }
    }
}
