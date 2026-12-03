package model;


import model.abstraction.Material;

public class Dvd extends Material {
    private static final int DEFAULT_LOAN_DAYS = 5;
    private final int durationMinutes;

    public Dvd(String id, String title, int durationMinutes, int totalCopies) {
        super(id, title, totalCopies);
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("DVD duration must be greater than zero.");
        }
        this.durationMinutes = durationMinutes;
    }

    @Override
    public int getLoanDurationDays() {
        return DEFAULT_LOAN_DAYS;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }
}