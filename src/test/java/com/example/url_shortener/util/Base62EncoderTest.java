package com.example.url_shortener.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class Base62EncoderTest {

    @ParameterizedTest
    @CsvSource({
            "0, 0",
            "1, 1",
            "9, 9",
            "10, a",
            "35, z",
            "36, A",
            "61, Z",
            "62, 10",
            "1000, g8",
            "1001, g9",
            "1002, ga"
    })
    void shouldEncodeValue(long value, String expected) {

        assertThat(Base62Encoder.encode(value))
                .isEqualTo(expected);
    }

    @ParameterizedTest
    @ValueSource(longs = {
            0,
            1,
            62,
            1000,
            1000000,
            Long.MAX_VALUE
    })
    void shouldEncodeAndDecodeValue(long value) {

        String encoded = Base62Encoder.encode(value);

        long decoded = Base62Encoder.decode(encoded);

        assertThat(decoded).isEqualTo(value);
    }

    @Test
    void shouldPadShortCode() {

        assertThat(Base62Encoder.encode(1000, 7))
                .isEqualTo("00000g8");
    }

    @Test
    void shouldNotTruncateLongCode() {

        assertThat(Base62Encoder.encode(1000, 1))
                .isEqualTo("g8");
    }

    @Test
    void shouldDecodePaddedCode() {

        assertThat(Base62Encoder.decode("00000g8"))
                .isEqualTo(1000L);
    }

    @Test
    void shouldRejectNegativeValue() {

        assertThatThrownBy(() -> Base62Encoder.encode(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectInvalidCharacter() {

        assertThatThrownBy(() -> Base62Encoder.decode("abc@"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectEmptyValue() {

        assertThatThrownBy(() -> Base62Encoder.decode(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectOverflow() {

        assertThatThrownBy(() ->
                Base62Encoder.decode("ZZZZZZZZZZZZZZ")
        ).isInstanceOf(ArithmeticException.class);
    }
}