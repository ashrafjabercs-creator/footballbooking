package com.mycompany.footballbooking;

public class Pitch {
    private int id;
    private String name;
    private double pricePerHour;

    public Pitch(int id, String name, double pricePerHour) {
        this.id = id; this.name = name; this.pricePerHour = pricePerHour;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPricePerHour() { return pricePerHour; }
    public void setPricePerHour(double p) { this.pricePerHour = p; }

    /** Text shown inside combo boxes, e.g. "Pitch A (5v5) - 20 JD/hr" */
    @Override
    public String toString() { return name + " - " + (pricePerHour == Math.floor(pricePerHour) ? String.valueOf((int) pricePerHour) : String.format("%.2f", pricePerHour)) + " JD/hr"; }
}
