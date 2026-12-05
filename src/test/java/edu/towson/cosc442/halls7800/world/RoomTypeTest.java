package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RoomTypeTest {

    @Test
    void roomTypeEnumContainsDocumentedKinds() {
        assertEquals(7, RoomType.values().length);
        assertEquals(RoomType.PLAIN, RoomType.valueOf("PLAIN"));
        assertEquals(RoomType.SHRINE, RoomType.valueOf("SHRINE"));
    }
}
