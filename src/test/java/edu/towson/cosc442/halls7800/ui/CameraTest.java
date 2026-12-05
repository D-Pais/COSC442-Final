package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CameraTest {

    @Test
    void cameraCentersSmallFloors() {
        assertEquals(-2, Camera.origin(10, 24, 20));
        assertEquals(-2, Camera.origin(1, 20, 16));
    }

    @Test
    void cameraTracksLargeFloorAndClampsEdges() {
        assertEquals(0, Camera.origin(5, 10, 30));
        assertEquals(10, Camera.origin(15, 10, 30));
        assertEquals(20, Camera.origin(29, 10, 30));
    }
}
