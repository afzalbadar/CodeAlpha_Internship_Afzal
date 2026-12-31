import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/** CodeAlpha Task 4: Hotel Reservation System
 * Submitted by: Mohammad Afzal Badar | Student ID: CA/DF1/443271
 */
public class HotelReservationSystem {
    private static final Scanner SC = new Scanner(System.in);
    private static final String DATA_FILE = "reservations.csv";
    private static final List<Room> rooms = new ArrayList<>();
    private static final List<Reservation> reservations = new ArrayList<>();
    private static int nextBookingId = 1001;

    enum RoomType { STANDARD, DELUXE, SUITE }
    static class Room {
        final int number; final RoomType type; final double rate;
        Room(int number, RoomType type, double rate) { this.number = number; this.type = type; this.rate = rate; }
    }
    static class Reservation {
        final int bookingId, roomNumber; final String guest; final LocalDate checkIn, checkOut;
        final double amount; String status;
        Reservation(int id, int room, String guest, LocalDate in, LocalDate out, double amount, String status) {
            bookingId=id; roomNumber=room; this.guest=guest; checkIn=in; checkOut=out; this.amount=amount; this.status=status;
        }
        boolean overlaps(LocalDate in, LocalDate out) {
            return status.equals("BOOKED") && in.isBefore(checkOut) && out.isAfter(checkIn);
        }
    }

    public static void main(String[] args) {
        seedRooms(); loadReservations();
        while (true) {
            System.out.println("\n========== HOTEL RESERVATION SYSTEM ==========");
            System.out.println("1. View rooms\n2. Search available rooms\n3. Book a room\n4. View booking details\n5. Cancel reservation\n0. Exit");
            switch (readInt("Choose an option: ")) {
                case 1: showRooms(); break;
                case 2: searchRooms(); break;
                case 3: bookRoom(); break;
                case 4: viewBooking(); break;
                case 5: cancelBooking(); break;
                case 0: saveReservations(); System.out.println("Data saved. Goodbye."); return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void seedRooms() {
        rooms.add(new Room(101, RoomType.STANDARD, 1800));
        rooms.add(new Room(102, RoomType.STANDARD, 1800));
        rooms.add(new Room(201, RoomType.DELUXE, 2800));
        rooms.add(new Room(202, RoomType.DELUXE, 2800));
        rooms.add(new Room(301, RoomType.SUITE, 4500));
    }
    private static void showRooms() {
        System.out.println("\nROOM INVENTORY (prices per night)");
        System.out.printf("%-10s %-12s %s%n", "ROOM", "CATEGORY", "RATE (INR)");
        for (Room r : rooms) System.out.printf("%-10d %-12s %.2f%n", r.number, r.type, r.rate);
    }
    private static void searchRooms() {
        LocalDate in = readDate("Check-in date (YYYY-MM-DD): ");
        LocalDate out = readDate("Check-out date (YYYY-MM-DD): ");
        if (!validDates(in, out)) return;
        RoomType type = readRoomTypeOptional();
        List<Room> available = availableRooms(in, out, type);
        if (available.isEmpty()) { System.out.println("No rooms available for those dates and category."); return; }
        System.out.println("Available rooms:");
        for (Room r : available) System.out.printf("Room %d | %s | INR %.2f/night%n", r.number, r.type, r.rate);
    }
    private static void bookRoom() {
        String guest = readText("Guest full name: ");
        LocalDate in = readDate("Check-in date (YYYY-MM-DD): ");
        LocalDate out = readDate("Check-out date (YYYY-MM-DD): ");
        if (!validDates(in, out)) return;
        RoomType type = readRoomTypeRequired();
        List<Room> available = availableRooms(in, out, type);
        if (available.isEmpty()) { System.out.println("Sorry, no rooms of that category are available."); return; }
        System.out.println("Available rooms:");
        for (Room r : available) System.out.printf("Room %d — INR %.2f/night%n", r.number, r.rate);
        int number = readInt("Choose room number: ");
        Room chosen = available.stream().filter(r -> r.number == number).findFirst().orElse(null);
        if (chosen == null) { System.out.println("That room is not available."); return; }
        long nights = java.time.temporal.ChronoUnit.DAYS.between(in, out);
        double total = nights * chosen.rate;
        System.out.printf("Stay: %d night(s) | Total: INR %.2f%n", nights, total);
        if (!readYesNo("Proceed with simulated payment? (y/n): ")) { System.out.println("Booking not created."); return; }
        System.out.println("Payment simulation: payment approved (demo only; no real money charged).");
        Reservation booking = new Reservation(nextBookingId++, number, guest, in, out, total, "BOOKED");
        reservations.add(booking); saveReservations(); printBooking(booking);
    }
    private static List<Room> availableRooms(LocalDate in, LocalDate out, RoomType type) {
        List<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (type != null && r.type != type) continue;
            boolean occupied = reservations.stream().anyMatch(b -> b.roomNumber == r.number && b.overlaps(in, out));
            if (!occupied) result.add(r);
        }
        return result;
    }
    private static void viewBooking() {
        int id = readInt("Booking ID: ");
        Reservation b = findBooking(id);
        if (b == null) System.out.println("Booking not found."); else printBooking(b);
    }
    private static void cancelBooking() {
        Reservation b = findBooking(readInt("Booking ID to cancel: "));
        if (b == null) { System.out.println("Booking not found."); return; }
        if (!b.status.equals("BOOKED")) { System.out.println("This booking is already cancelled."); return; }
        if (readYesNo("Confirm cancellation? (y/n): ")) { b.status = "CANCELLED"; saveReservations(); System.out.println("Reservation cancelled."); }
        else System.out.println("Cancellation aborted.");
    }
    private static void printBooking(Reservation b) {
        System.out.println("\n----------- BOOKING DETAILS -----------");
        System.out.println("Booking ID : " + b.bookingId + "\nGuest      : " + b.guest + "\nRoom       : " + b.roomNumber +
                "\nCheck-in   : " + b.checkIn + "\nCheck-out  : " + b.checkOut + "\nTotal      : INR " + String.format(Locale.US, "%.2f", b.amount) +
                "\nStatus     : " + b.status);
        System.out.println("---------------------------------------");
    }
    private static Reservation findBooking(int id) { return reservations.stream().filter(b -> b.bookingId == id).findFirst().orElse(null); }
    private static boolean validDates(LocalDate in, LocalDate out) {
        if (!out.isAfter(in)) { System.out.println("Check-out must be after check-in."); return false; }
        if (in.isBefore(LocalDate.now())) { System.out.println("Check-in cannot be in the past."); return false; }
        return true;
    }
    private static LocalDate readDate(String prompt) {
        while (true) { try { System.out.print(prompt); return LocalDate.parse(SC.nextLine().trim()); }
            catch (DateTimeParseException e) { System.out.println("Use the date format YYYY-MM-DD."); } }
    }
    private static RoomType readRoomTypeRequired() { while (true) { RoomType t = readRoomTypeOptional(); if (t != null) return t; System.out.println("Choose Standard, Deluxe, or Suite."); } }
    private static RoomType readRoomTypeOptional() {
        System.out.print("Room category (Standard/Deluxe/Suite): ");
        String s = SC.nextLine().trim().toUpperCase(Locale.ROOT);
        if (s.isEmpty()) return null;
        try { return RoomType.valueOf(s); } catch (IllegalArgumentException e) { System.out.println("Unknown category; searching all categories."); return null; }
    }
    private static String readText(String p) { while (true) { System.out.print(p); String s=SC.nextLine().trim(); if(!s.isEmpty()) return s; System.out.println("Cannot be empty."); } }
    private static int readInt(String p) { while(true) { try { System.out.print(p); return Integer.parseInt(SC.nextLine().trim()); } catch(NumberFormatException e) { System.out.println("Enter a whole number."); } } }
    private static boolean readYesNo(String p) { while(true) { System.out.print(p); String s=SC.nextLine().trim(); if(s.equalsIgnoreCase("y")) return true; if(s.equalsIgnoreCase("n")) return false; System.out.println("Enter y or n."); } }

    private static void saveReservations() {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(Paths.get(DATA_FILE)))) {
            out.println("id,room,guest,checkIn,checkOut,amount,status");
            for (Reservation b : reservations) out.printf(Locale.US, "%d,%d,%s,%s,%s,%.2f,%s%n", b.bookingId, b.roomNumber,
                    b.guest.replace(",", " "), b.checkIn, b.checkOut, b.amount, b.status);
        } catch (IOException e) { System.out.println("Warning: could not save reservations: " + e.getMessage()); }
    }
    private static void loadReservations() {
        Path path = Paths.get(DATA_FILE); if (!Files.exists(path)) return;
        try {
            List<String> lines = Files.readAllLines(path);
            for (int i=1; i<lines.size(); i++) {
                String[] p = lines.get(i).split(",", -1); if (p.length != 7) continue;
                Reservation b = new Reservation(Integer.parseInt(p[0]), Integer.parseInt(p[1]), p[2], LocalDate.parse(p[3]), LocalDate.parse(p[4]), Double.parseDouble(p[5]), p[6]);
                reservations.add(b); nextBookingId = Math.max(nextBookingId, b.bookingId + 1);
            }
        } catch (Exception e) { System.out.println("Warning: saved reservation file could not be fully read: " + e.getMessage()); }
    }
}
