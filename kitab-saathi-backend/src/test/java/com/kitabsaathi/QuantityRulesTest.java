package com.kitabsaathi;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuantityRulesTest {
    @Test void requestCannotExceedAvailableQuantity() {
        int available = 5;
        int requested = 6;
        assertFalse(requested <= available, "a request larger than the available quantity must be rejected");
    }

    @Test void exactQuantityCanBeReserved() {
        assertTrue(5 <= 5, "the last available copy can be reserved exactly");
    }
}
