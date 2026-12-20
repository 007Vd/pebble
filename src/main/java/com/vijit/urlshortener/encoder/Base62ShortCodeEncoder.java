package com.vijit.urlshortener.encoder;

import org.springframework.stereotype.Component;

/**
 * Reversible Base62 conversion. Alphabet order is part of the public URL format;
 * changing it after deployment would make existing short codes decode differently.
 */
@Component
public class Base62ShortCodeEncoder implements ShortCodeEncoder {

    public static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int RADIX = ALPHABET.length();

    @Override
    public String encode(long value) {
        if (value < 0) {
            throw new IllegalArgumentException("ID must be non-negative");
        }
        if (value == 0) {
            return "0";
        }

        StringBuilder result = new StringBuilder();
        long remaining = value;
        while (remaining > 0) {
            int remainder = (int) (remaining % RADIX);
            result.append(ALPHABET.charAt(remainder));
            remaining /= RADIX;
        }
        return result.reverse().toString();
    }

    @Override
    public long decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            throw new IllegalArgumentException("Encoded value must not be empty");
        }

        long result = 0;
        for (int i = 0; i < encoded.length(); i++) {
            int digit = ALPHABET.indexOf(encoded.charAt(i));
            if (digit < 0) {
                throw new IllegalArgumentException("Invalid Base62 character: " + encoded.charAt(i));
            }
            try {
                result = Math.addExact(Math.multiplyExact(result, RADIX), digit);
            } catch (ArithmeticException exception) {
                throw new IllegalArgumentException("Encoded value exceeds the supported ID range", exception);
            }
        }
        return result;
    }
}
