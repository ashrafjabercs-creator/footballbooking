package com.mycompany.footballbooking;

import java.time.LocalDate;
import java.time.LocalTime;

public class Booking {
    private int id;
    private Pitch pitch;
    private String customerName, phone;
    private LocalDate date;
    private LocalTime start, end;
    private boolean paid;
    private int players = 10;
    private String notes = "";

    public Booking(int id, Pitch pitch, String customerName, String phone,
                   LocalDate date, LocalTime start, LocalTime end, boolean paid) {
        this.id = id; this.pitch = pitch; this.customerName = customerName; this.phone = phone;
        this.date = date; this.start = start; this.end = end; this.paid = paid;
    }
    public int getId() { return id; }
    public Pitch getPitch() { return pitch; }
    public String getCustomerName() { return customerName; }
    public String getPhone() { return phone; }
    public LocalDate getDate() { return date; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }
    public boolean isPaid() { return paid; }
    public void setPaid(boolean paid) { this.paid = paid; }
    public int getPlayers() { return players; }
    public String getNotes() { return notes; }
    public void setExtras(int players, String notes) { this.players = players; this.notes = notes; }

    public void update(Pitch pitch, String name, String phone, LocalDate date,
                       LocalTime start, LocalTime end, boolean paid) {
        this.pitch = pitch; this.customerName = name; this.phone = phone;
        this.date = date; this.start = start; this.end = end; this.paid = paid;
    }

    /** Price = hourly rate x number of hours. */
    public double getPrice() {
        double hours = java.time.Duration.between(start, end).toMinutes() / 60.0;
        return hours * pitch.getPricePerHour();
    }
}
