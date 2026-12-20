package com.vijit.urlshortener.encoder;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Base62ShortCodeEncoderTest {

    private final Base62ShortCodeEncoder encoder = new Base62ShortCodeEncoder();

    @Test
    void encodesKnownValues() {
        assertEquals("0", encoder.encode(0));
        assertEquals("1", encoder.encode(1));
        assertEquals("Z", encoder.encode(61));
        assertEquals("10", encoder.encode(62));
        assertEquals("21", encoder.encode(125));
    }

    @Test
    void roundTripsBoundaryAndRepresentativeValues() {
        long[] values = {0, 1, 9, 10, 61, 62, 125, 1_000, 1_000_000, Long.MAX_VALUE};
        for (long value : values) {
            assertEquals(value, encoder.decode(encoder.encode(value)));
        }
    }

    @Test
    void rejectsNegativeValuesAndInvalidEncodedValues() {
        assertThrows(IllegalArgumentException.class, () -> encoder.encode(-1));
        assertThrows(IllegalArgumentException.class, () -> encoder.decode(""));
        assertThrows(IllegalArgumentException.class, () -> encoder.decode("a-1"));
        assertThrows(IllegalArgumentException.class, () -> encoder.decode("zzzzzzzzzzzzzzzzzzzzzz"));
    }
}
