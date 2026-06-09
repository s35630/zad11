import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("S001", "Anna Kowalska",   "12c", 120));
        students.add(new Student("S002", "Marek Nowak",     "12c",  40));
        students.add(new Student("S003", "Julia Zielinska", "13a",   0));

        List<Equipment> equipment = new ArrayList<>();
        equipment.add(new LaptopSet("E001", "Lenovo ThinkPad Lab",   80,  32, true));
        equipment.add(new LaptopSet("E002", "Dell XPS Demo",        100,  16, false));
        equipment.add(new CameraKit("E003", "Sony Content Kit",      90,   3, true));
        equipment.add(new CameraKit("E004", "Canon Interview Kit",   70,   1, true));

        DiscountPolicy discountPolicy = new LoyaltyDiscountPolicy();
        ReservationService service = new ReservationService(students, equipment, discountPolicy);

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("\n=== LISTA STUDENTÓW ===");
                    for (Student s : service.getStudents()) System.out.println(s);
                    break;
                case "2":
                    System.out.println("\n=== LISTA SPRZĘTU ===");
                    for (Equipment e : service.getEquipmentList()) System.out.println(e.getDisplayText());
                    break;
                case "3":
                    createReservation(service, scanner);
                    break;
                case "4":
                    returnEquipment(service, scanner);
                    break;
                case "5":
                    service.printActiveReservations();
                    break;
                case "6":
                    service.printReport();
                    break;
                case "0":
                    System.out.println("Do widzenia!");
                    running = false;
                    break;
                default:
                    System.out.println("Nieznana opcja. Spróbuj ponownie.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n================================");
        System.out.println("   MediaLab – System Rezerwacji");
        System.out.println("================================");
        System.out.println("1. Lista studentów");
        System.out.println("2. Lista sprzętu");
        System.out.println("3. Nowa rezerwacja");
        System.out.println("4. Zwróć sprzęt");
        System.out.println("5. Aktywne rezerwacje");
        System.out.println("6. Raport zakończonych rezerwacji");
        System.out.println("0. Zakończ");
        System.out.print("\nWybór: ");
    }

    private static void createReservation(ReservationService service, Scanner scanner) {
        System.out.print("Podaj id studenta: ");
        String studentId = scanner.nextLine().trim();
        System.out.print("Podaj id sprzętu: ");
        String equipmentId = scanner.nextLine().trim();
        System.out.print("Podaj liczbę dni (1–14): ");
        String daysStr = scanner.nextLine().trim();
        try {
            int days = Integer.parseInt(daysStr);
            service.createReservation(studentId, equipmentId, days);
        } catch (NumberFormatException e) {
            System.out.println("Błąd: podaj liczbę całkowitą.");
        }
    }

    private static void returnEquipment(ReservationService service, Scanner scanner) {
        System.out.print("Podaj id rezerwacji: ");
        String reservationId = scanner.nextLine().trim();
        service.returnEquipment(reservationId);
    }
}