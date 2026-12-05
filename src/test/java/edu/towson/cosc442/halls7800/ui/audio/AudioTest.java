package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AudioTest {

    @Test
    void synthProducesFrequencyAndPcm() {
        assertEquals(440.0, Synth.frequency(69), 0.001);
        assertTrue(Synth.frequency(81) > Synth.frequency(69));
        assertEquals(2205, Synth.samples(0.1));

        float[] buffer = new float[Synth.samples(0.01)];
        Synth.tone(buffer, 0, buffer.length, 440, 440, Synth.Wave.SQUARE, 0.5, 0.3);
        byte[] pcm = Synth.toPcm(buffer, 1.0);
        assertEquals(buffer.length * 2, pcm.length);
    }

    @Test
    void everyOscillatorShapeAndSoundCanRender() {
        for (Synth.Wave wave : Synth.Wave.values()) {
            float[] buffer = new float[100];
            Synth.tone(buffer, 0, buffer.length, 220, 880, wave, 0.5, 0.2);
            if (wave == Synth.Wave.REST) {
                assertEquals(0.0f, buffer[10]);
            }
            assertTrue(Synth.toPcm(buffer, 2.0).length > 0);
        }
        for (Sound sound : Sound.values()) {
            assertTrue(sound.render(0.5).length > 0);
        }
    }

    @Test
    void pcmClipsAndRetainsLittleEndianBytes() {
        byte[] pcm = Synth.toPcm(new float[]{2.0f, -2.0f}, 1.0);
        assertEquals((byte) (32000 & 0xff), pcm[0]);
        assertEquals((byte) ((32000 >> 8) & 0xff), pcm[1]);
        assertFalse(pcm.length == 0);
    }
}
