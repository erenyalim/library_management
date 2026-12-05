package model.member;

import exception.rule.InvalidOperationException;
import model.abstraction.Member;

public class FacultyMember extends Member {
    private final String department;

    public FacultyMember(String id, String fullName, String department) {
        super(id, fullName);
        if (department == null || department.isBlank()) {
            throw new InvalidOperationException("Department cannot be null or blank.");
        }
        this.department = department.trim();
    }

    public String getDepartment() {
        return department;
    }
}