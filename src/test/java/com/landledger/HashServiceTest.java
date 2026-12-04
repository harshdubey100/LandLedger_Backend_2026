package com.landledger;

import com.landledger.service.HashService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HashServiceTest {
    private final HashService hashes = new HashService();

    @Test
    void sameDataGivesSameHash() {
        String a = hashes.makeRecordHash("L1", "452", "A", "2", "AGRI", "{}", "salt");
        String b = hashes.makeRecordHash("L1", "452", "A", "2", "AGRI", "{}", "salt");
        assertEquals(a, b);
    }

    @Test
    void ownerChangeChangesHash() {
        String a = hashes.makeRecordHash("L1", "452", "A", "2", "AGRI", "{}", "salt");
        String b = hashes.makeRecordHash("L1", "452", "B", "2", "AGRI", "{}", "salt");
        assertNotEquals(a, b);
    }

    @Test
    void eventLinksPrevious() {
        String first = hashes.makeEventHash("L1", "REGISTER", "U1", "U2", null, "{}");
        String second = hashes.makeEventHash("L1", "TRANSFER", "U1", "U2", first, "{}");
        assertNotEquals(first, second);
    }
}
