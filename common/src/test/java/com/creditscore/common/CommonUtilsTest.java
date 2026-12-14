package com.creditscore.common;

import com.creditscore.common.crypto.AesEncryptor;
import com.creditscore.common.security.AuthUser;
import com.creditscore.common.security.JwtService;
import com.creditscore.common.serialization.PartialMaskingSerializer;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommonUtilsTest {

    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test
    void jwtRoundTripKeepsClaims() {
        JwtService jwt = new JwtService(SECRET, 5);
        String token = jwt.generate(new AuthUser(7L, "alice", "alice@example.com", AuthUser.CUSTOMER));
        AuthUser parsed = jwt.parse(token);
        assertEquals(7L, parsed.getUserId());
        assertEquals("alice", parsed.getUsername());
        assertEquals(AuthUser.CUSTOMER, parsed.getRole());
        assertFalse(parsed.isOfficer());
    }

    @Test
    void jwtSignedWithAnotherSecretIsRejected() {
        String token = new JwtService(SECRET, 5).generate(new AuthUser(1L, "bob", "b@x.com", AuthUser.OFFICER));
        JwtService other = new JwtService("a-completely-different-secret-value-0000", 5);
        assertThrows(JwtException.class, () -> other.parse(token));
    }

    @Test
    void maskingHidesPersonalData() {
        assertEquals("j***@gmail.com", PartialMaskingSerializer.mask("john@gmail.com"));
        assertEquals("****6789", PartialMaskingSerializer.mask("123456789"));
        assertEquals("****", PartialMaskingSerializer.mask("abc"));
    }

    @Test
    void aesEncryptsAndDecrypts() {
        AesEncryptor aes = new AesEncryptor("secret");
        String cipher = aes.encrypt("{\"income\":5000}");
        assertNotEquals("{\"income\":5000}", cipher);
        assertEquals("{\"income\":5000}", aes.decrypt(cipher));
    }
}
