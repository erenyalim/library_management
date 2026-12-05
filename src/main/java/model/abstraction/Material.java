package model.abstraction;

import exception.record.MaterialNotAvailableException;
import exception.rule.InvalidOperationException;

public abstract class Material {
    private final String id;
    private final String title;
    private final int totalCopies;
    private int availableCopies;

    protected Material(String id, String title, int totalCopies) {
        if (id == null || id.isBlank()) {
            throw new InvalidOperationException("Material ID cannot be null or blank.");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidOperationException("Material title cannot be null or blank.");
        }
        if (totalCopies <= 0) {
            throw new InvalidOperationException("Total copies must be greater than zero.");
        }
        this.id = id.trim();
        this.title = title.trim();
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public abstract int getLoanDurationDays();

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void borrowCopy() {
        if (availableCopies <= 0) {
            throw new MaterialNotAvailableException("No available copies for material: " + id);
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new InvalidOperationException("All copies are already returned for material: " + id);
        }
        availableCopies++;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }
}