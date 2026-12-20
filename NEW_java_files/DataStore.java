package com.mycompany.footballbooking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * In-memory data for the Phase 3 prototype.
 * In Phase 4 this class will be replaced by real database (MySQL/SQLite) access.
 */
public class DataStore {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public static final List<User> users = new ArrayList<>();
    public static final List<Pitch> pitches = new ArrayList<>();
    public static final List<Booking> bookings = new ArrayList<>();
    private static int nextPitchId = 1, nextBookingId = 101;
    public static User currentUser;
    /** Date of the demo bookings (also the default date on screens). */
    public static final LocalDate DEMO_DATE = LocalDate.of(2026, 11, 20);

    static {
        users.add(new User(1, "staff1", "1234", "staff"));
        users.add(new User(2, "owner", "admin123", "admin"));

        Pitch a = addPitch("Pitch A (5v5)", 20.00);
        Pitch b = addPitch("Pitch B (7v7)", 30.00);

        LocalDate d = LocalDate.of(2026, 11, 20);
        addBooking(a, "Ahmad Khaled", "0791234567", d, t(17), t(18), true);
        addBooking(b, "Omar Samer", "0789876543", d, t(18), t(19), false);
        addBooking(a, "Khaled Nasser", "0795551122", d, t(19), t(20), true);
        addBooking(b, "Yousef Ali", "0788881234", d, t(20), t(21), true);
        addBooking(a, "Hamza Odeh", "0777770011", d, t(21), t(22), true);
        addBooking(b, "Sami Jaber", "0799990022", d, t(16), t(17), true);
    }

    private static LocalTime t(int h) { return LocalTime.of(h, 0); }

    public static User login(String username, String password) {
        for (User u : users)
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) return u;
        return null;
    }

    public static Pitch addPitch(String name, double price) {
        Pitch p = new Pitch(nextPitchId++, name, price);
        pitches.add(p);
        return p;
    }

    public static Booking addBooking(Pitch p, String name, String phone, LocalDate d,
                                     LocalTime s, LocalTime e, boolean paid) {
        Booking b = new Booking(nextBookingId++, p, name, phone, d, s, e, paid);
        bookings.add(b);
        return b;
    }

    /** True if another booking on the same pitch/date overlaps the given time range. */
    public static boolean hasConflict(Pitch p, LocalDate d, LocalTime s, LocalTime e, int ignoreBookingId) {
        for (Booking b : bookings) {
            if (b.getId() == ignoreBookingId) continue;
            if (b.getPitch() == p && b.getDate().equals(d)
                    && s.isBefore(b.getEnd()) && e.isAfter(b.getStart())) return true;
        }
        return false;
    }

    public static List<Booking> search(LocalDate d, String customerText) {
        List<Booking> out = new ArrayList<>();
        for (Booking b : bookings) {
            if (d != null && !b.getDate().equals(d)) continue;
            if (customerText != null && !customerText.isEmpty()
                    && !b.getCustomerName().toLowerCase().contains(customerText.toLowerCase())) continue;
            out.add(b);
        }
        return out;
    }
}
