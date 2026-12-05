package model.material;

import exception.rule.InvalidOperationException;
import model.abstraction.Material;

public class Book extends Material {
    private static final int DEFAULT_LOAN_DAYS = 14;
    private final String author;

    public Book(String id, String title, String author, int totalCopies) {
        super(id, title, totalCopies);
        if (author == null || author.isBlank()) {
            throw new InvalidOperationException("Book author cannot be null or blank.");
        }
        this.author = author.trim();
    }

    @Override
    public int getLoanDurationDays() {
        return DEFAULT_LOAN_DAYS;
    }

    public String getAuthor() {
        return author;
    }
}