package M_LabActivity3;


import java.util.ArrayList;
import java.util.Scanner;

// Class na nagre-represent ng isang patient sa Blood Bank
class BloodBank {
    // Private fields para sa encapsulation
    private String bloodType; // Blood type ng patient (A, B, AB, O)
    private String rhFactor;   // Rhesus factor (+ o -)

    // Default constructor
    public BloodBank() {
        bloodType = ""; // Initialize empty
        rhFactor = "";
    }

    // Setter method para sa blood type na may validation
    public void setBloodType(String bt) {
        bt = bt.toUpperCase().trim(); // Convert sa uppercase at alisin extra spaces
        if (bt.equals("A") || bt.equals("B") || bt.equals("AB") || bt.equals("O")) {
            bloodType = bt; // Acceptable value, i-assign sa field
        } else {
            System.out.println("Invalid blood type! Please enter A, B, AB, or O.");
            bloodType = ""; // Reset kung invalid
        }
    }

    // Setter method para sa Rh factor na may validation
    public void setRhFactor(String rh) {
        rh = rh.trim(); // Alisin spaces
        if (rh.equals("+") || rh.equals("-")) {
            rhFactor = rh; // Acceptable value
        } else {
            System.out.println("Invalid Rhesus factor! Please enter + or -.");
            rhFactor = ""; // Reset kung invalid
        }
    }

    // Getter method para makuha ang blood type
    public String getBloodType() {
        return bloodType;
    }

    // Getter method para makuha ang Rh factor
    public String getRhFactor() {
        return rhFactor;
    }

    // Method para i-display ang blood info ng patient
    public void displayBloodInfo() {
        if (!bloodType.equals("") && !rhFactor.equals("")) {
            System.out.println(bloodType + rhFactor + " is added to the blood bank.");
        }
    }
}

// Main class na nagra-run ng Blood Bank System
public class RunBloodData {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in); // Scanner para sa user input
        ArrayList<BloodBank> patients = new ArrayList<>(); // List para sa multiple patients

        System.out.println("=== Welcome to the Blood Bank System ===");

        boolean continueInput = true; // Flag kung gusto pang mag-add ng patient
        while (continueInput) {
            BloodBank patient = new BloodBank(); // Gumawa ng bagong patient object

            // Loop hanggang sa valid ang blood type
            while (patient.getBloodType().equals("")) {
                System.out.print("\nEnter blood type of patient (A, B, AB, O): ");
                String btInput = scanner.nextLine();
                patient.setBloodType(btInput); // Gamitin ang setter para sa validation
            }

            // Loop hanggang sa valid ang Rh factor
            while (patient.getRhFactor().equals("")) {
                System.out.print("Enter the Rhesus Factor (+ or -): ");
                String rhInput = scanner.nextLine();
                patient.setRhFactor(rhInput); // Gamitin ang setter para sa validation
            }

            // I-add ang patient sa list
            patients.add(patient);

            // display the newly added patient
            patient.displayBloodInfo();

            // If want to add another patient
            System.out.print("\nDo you want to add another patient? (yes/no): ");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (!choice.equals("yes") && !choice.equals("y")) {
                continueInput = false; // Stop loop kung hindi "yes"
            }
        }

        // Display ng lahat ng patients na na-add
        System.out.println("\n=== Summary of Blood Bank ===");
        for (int i = 0; i < patients.size(); i++) {
            System.out.print("Patient " + (i + 1) + ": ");
            patients.get(i).displayBloodInfo(); // Tawagin ang display method ng bawat patient
        }

        System.out.println("\nThank you for using the Blood Bank System!");
        scanner.close(); // close the scanner
    }
}
