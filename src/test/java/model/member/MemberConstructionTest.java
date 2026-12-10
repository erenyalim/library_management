package model.member;

import exception.rule.InvalidOperationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MemberConstructionTest {

    @Test
    void studentShouldRejectBlankMemberId() {
        assertThrows(
                InvalidOperationException.class,
                () -> new Student(" ", "Test Student", "ST-1")
        );
    }

    @Test
    void studentShouldRejectBlankFullName() {
        assertThrows(
                InvalidOperationException.class,
                () -> new Student("S-1", " ", "ST-1")
        );
    }

    @Test
    void studentShouldRejectBlankStudentNumber() {
        assertThrows(
                InvalidOperationException.class,
                () -> new Student("S-1", "Test Student", " ")
        );
    }

    @Test
    void facultyMemberShouldRejectBlankDepartment() {
        assertThrows(
                InvalidOperationException.class,
                () -> new FacultyMember("F-1", "Test Faculty", " ")
        );
    }
}
