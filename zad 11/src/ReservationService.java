import java.util.ArrayList;
import java.util.List;

public class ReservationService {
    private final List<Student> students;
    private final List<Equipment> equipmentList;
    private final List<Reservation> reservations;
    private final DiscountPolicy discountPolicy;
    private int reservationCounter = 1;

    public ReservationService(List<Student> students, List<Equipment> equipmentList, DiscountPolicy discountPolicy) {
        this.students = students;
        this.equipmentList = equipmentList;
        this.reservations = new ArrayList<>();
        this.discountPolicy = discountPolicy;
    }

    public Reservation createReservation(String studentId, String equipmentId, int days) {
        Student student = findStudentById(studentId);
        if (student == null) {
            System.out.println("Błąd: student o id \"" + studentId + "\" nie istnieje.");
            return null;
        }

        Equipment equipment = findEquipmentById(equipmentId);
        if (equipment == null) {
            System.out.println("Błąd: sprzęt o id \"" + equipmentId + "\" nie istnieje.");
            return null;
        }

        if (!equipment.isAvailable()) {
            System.out.println("Błąd: sprzęt " + equipmentId + " nie jest dostępny.");
            return null;
        }

        if (days < 1 || days > 14) {
            System.out.println("Błąd: liczba dni musi być z zakresu 1–14.");
            return null;
        }

        String reservationId = String.format("R%03d", reservationCounter++);
        Reservation reservation = new Reservation(reservationId, student, equipment, days);
        equipment.setAvailable(false);
        reservations.add(reservation);

        double cost = reservation.calculateTotalCost(discountPolicy);
        System.out.println("\nUtworzono rezerwację " + reservationId + ".");
        System.out.println("Sprzęt: " + equipment.getName());
        System.out.printf("Koszt: %.2f PLN%n", cost);
        System.out.println("Status: " + reservation.getStatus());

        return reservation;
    }

    public void returnEquipment(String reservationId) {
        Reservation reservation = findReservationById(reservationId);
        if (reservation == null) {
            System.out.println("Błąd: rezerwacja o id \"" + reservationId + "\" nie istnieje.");
            return;
        }

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            System.out.println("Błąd: rezerwacja " + reservationId + " nie ma statusu ACTIVE.");
            return;
        }

        double cost = reservation.calculateTotalCost(discountPolicy);
        reservation.setStatus(ReservationStatus.RETURNED);
        reservation.getEquipment().setAvailable(true);

        int pointsEarned = (int) (cost / 10);
        reservation.getStudent().addLoyaltyPoints(pointsEarned);

        System.out.printf("Zwrócono sprzęt. Student otrzymał %d punktów lojalnościowych.%n", pointsEarned);
    }

    public void printActiveReservations() {
        System.out.println("\n=== AKTYWNE REZERWACJE ===");
        boolean found = false;
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.ACTIVE) {
                System.out.println(r.getDisplayText());
                found = true;
            }
        }
        if (!found) System.out.println("Brak aktywnych rezerwacji.");
    }

    public void printReport() {
        System.out.println("\n=== RAPORT ZAKOŃCZONYCH REZERWACJI ===");
        double totalRevenue = 0;
        boolean found = false;

        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.RETURNED) {
                double cost = r.calculateTotalCost(discountPolicy);
                System.out.println(r.getDisplayText());
                System.out.printf("  Koszt: %.2f PLN%n", cost);
                totalRevenue += cost;
                found = true;
            }
        }

        if (!found) System.out.println("Brak zakończonych rezerwacji.");
        System.out.printf("%nŁączny przychód: %.2f PLN%n", totalRevenue);

        Student topStudent = null;
        for (Student s : students) {
            if (topStudent == null || s.getLoyaltyPoints() > topStudent.getLoyaltyPoints()) {
                topStudent = s;
            }
        }
        if (topStudent != null) {
            System.out.println("Najlepszy student: " + topStudent.getFullName()
                    + " (" + topStudent.getLoyaltyPoints() + " pkt)");
        }
    }

    public List<Student> getStudents() { return students; }
    public List<Equipment> getEquipmentList() { return equipmentList; }

    private Student findStudentById(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id)) return s;
        }
        return null;
    }

    private Equipment findEquipmentById(String id) {
        for (Equipment e : equipmentList) {
            if (e.getId().equalsIgnoreCase(id)) return e;
        }
        return null;
    }

    private Reservation findReservationById(String id) {
        for (Reservation r : reservations) {
            if (r.getId().equalsIgnoreCase(id)) return r;
        }
        return null;
    }
}