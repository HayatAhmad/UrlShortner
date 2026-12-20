package com.example.url_shortener.util;

public final class Base62Encoder {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

    private static final int BASE = ALPHABET.length();

    private Base62Encoder(){}

    public static String encode(long value){
        if(value < 0){
            throw new IllegalArgumentException("Value must not be negative");
        }

        StringBuilder result = new StringBuilder();

        do {
            int remainder = (int) (value % BASE);

            result.append(ALPHABET.charAt(remainder));

            value = value / BASE;

        } while (value > 0);

        return result.reverse().toString();
    }

    public static String encode(long value, int minLength) {

        if (minLength < 1) {
            throw new IllegalArgumentException(
                    "Minimum length must be positive"
            );
        }

        String encoded = encode(value);

        if (encoded.length() >= minLength) {
            return encoded;
        }

        return "0".repeat(minLength - encoded.length())
                + encoded;
    }

    public static long decode(String encoded) {

        if (encoded == null || encoded.isBlank()) {
            throw new IllegalArgumentException(
                    "Encoded value must not be empty"
            );
        }

        long result = 0;

        for (char character : encoded.toCharArray()) {

            int index = ALPHABET.indexOf(character);

            if (index == -1) {
                throw new IllegalArgumentException(
                        "Invalid Base62 character: " + character
                );
            }

            result = Math.addExact(
                    Math.multiplyExact(result, BASE),
                    index
            );
        }

        return result;
    }
}
