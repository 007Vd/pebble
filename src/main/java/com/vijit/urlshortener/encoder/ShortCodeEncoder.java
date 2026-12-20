package com.vijit.urlshortener.encoder;

public interface ShortCodeEncoder {
    String encode(long value);
    long decode(String encoded);
}
