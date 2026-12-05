package model.member;

import exception.rule.InvalidOperationException;
import model.abstraction.Member;

public class Student extends Member {
    private final String studentNumber;

    public Student(String id, String fullName, String studentNumber) {
        super(id, fullName);
        if (studentNumber == null || studentNumber.isBlank()) {
            throw new InvalidOperationException("Student number cannot be null or blank.");
        }
        this.studentNumber = studentNumber.trim();
    }

    public String getStudentNumber() {
        return studentNumber;
    }
}