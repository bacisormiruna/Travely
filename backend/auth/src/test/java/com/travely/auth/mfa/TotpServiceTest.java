package com.travely.auth.mfa;

import com.travely.auth.security.twofactor.Base32;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class TotpServiceTest {

    private static final byte[] RFC_SECRET = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);

    @Test
    void generatesCodeFromRfc6238TestVector() {
        assertEquals("287082", TotpService.generateCode(RFC_SECRET, 59 / 30));
    }

    @Test
    void generatesCodeForLaterTimestamp() {
        assertEquals("081804", TotpService.generateCode(RFC_SECRET, 1111111109L / 30));
    }

    @Test
    void base32RoundTrip() {
        byte[] original = "Travely secret!".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(original, Base32.decode(Base32.encode(original)));
    }

    @Test
    void rejectsInvalidCodeFormat() {
        TotpService service = new TotpService("Travely");
        String secret = service.generateSecret();

        assertTrue(service.verify(secret, "12345", null).isEmpty());
        assertTrue(service.verify(secret, "abcdef", null).isEmpty());
        assertTrue(service.verify(secret, null, null).isEmpty());
    }
}
