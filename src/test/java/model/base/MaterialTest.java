package model.base;

import exception.rule.InvalidOperationException;
import exception.rule.MaterialNotAvailableException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaterialTest {

    @Test
    void shouldTrackCopiesAsTheyAreBorrowedAndReturned() {
        Material material = createMaterial(2);

        material.borrowCopy();
        assertEquals(1, material.getAvailableCopies());
        assertTrue(material.isAvailable());

        material.returnCopy();
        assertEquals(2, material.getAvailableCopies());
    }

    @Test
    void shouldRejectBorrowingWhenNoCopiesAreAvailable() {
        Material material = createMaterial(1);
        material.borrowCopy();

        assertFalse(material.isAvailable());
        assertThrows(MaterialNotAvailableException.class, material::borrowCopy);
    }

    @Test
    void shouldRejectReturningWhenAllCopiesAreAlreadyAvailable() {
        Material material = createMaterial(1);

        assertThrows(InvalidOperationException.class, material::returnCopy);
    }

    @Test
    void shouldRejectInvalidMaterialDetails() {
        assertThrows(InvalidOperationException.class, () -> createMaterial(0));
    }

    @Test
    void shouldRejectBlankMaterialId() {
        assertThrows(
                InvalidOperationException.class,
                () -> new Material(" ", "Test material", 1) {
                    @Override
                    public int getLoanDurationDays() {
                        return 1;
                    }
                }
        );
    }

    @Test
    void shouldRejectBlankMaterialTitle() {
        assertThrows(
                InvalidOperationException.class,
                () -> new Material("M-1", " ", 1) {
                    @Override
                    public int getLoanDurationDays() {
                        return 1;
                    }
                }
        );
    }

    private Material createMaterial(int totalCopies) {
        return new Material("M-1", "Test material", totalCopies) {
            @Override
            public int getLoanDurationDays() {
                return 1;
            }
        };
    }
}
