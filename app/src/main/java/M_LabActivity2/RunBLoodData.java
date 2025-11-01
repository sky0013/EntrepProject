package M_LabActivity2;


import java.util.Scanner;

public class RunBLoodData {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.print("Enter blood type (O, A, B, AB) or 'Exit' to stop: ");
            String bloodType = scanner.nextLine().trim().toUpperCase();

            if (bloodType.equalsIgnoreCase("Exit")) {
                System.out.println("Application terminated successfully.");
                break;
            }

            // Validate blood type input
            if (!isValidBloodType(bloodType) && !bloodType.isEmpty()) {
                System.out.println("Invalid blood type. Valid options are: O, A, B, AB.\n");
                continue;
            }

            System.out.print("Enter Rhesus factor (+ or -) or press Enter for default: ");
            String rhFactor = scanner.nextLine().trim();

            if (rhFactor.equalsIgnoreCase("Exit")) {
                System.out.println("Application terminated successfully.");
                break;
            }

            // Validate Rhesus factor input
            if (!isValidRhFactor(rhFactor) && !rhFactor.isEmpty()) {
                System.out.println("Invalid Rhesus factor! Must be + or - only.\n");
                continue;
            }

            BloodData bloodData;

            if (bloodType.isEmpty() || rhFactor.isEmpty()) {
                bloodData = new BloodData(); // Uses O+
            } else {
                bloodData = new BloodData(bloodType, rhFactor);
            }

            bloodData.display();
            System.out.println();
        }

        scanner.close();
    }

    private static boolean isValidBloodType(String type) {
        return type.equals("O") || type.equals("A") || type.equals("B") || type.equals("AB");
    }

    private static boolean isValidRhFactor(String factor) {
        return factor.equals("+") || factor.equals("-");
    }
}

  