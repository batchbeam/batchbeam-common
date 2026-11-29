package com.batchbeam.common.unsubscribe;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UnsubscribeTokenCodecTest {

    private static final String SECRET = "12345678901234567890123456789012";
    private static final String OTHER_SECRET = "00000000000000000000000000000000";

    private final UnsubscribeTokenCodec codec = new UnsubscribeTokenCodec(SECRET);
    private final UnsubscribeClaims claims =
            new UnsubscribeClaims(UUID.randomUUID(), UUID.randomUUID(), "Jane.Doe@Example.com");

    @ParameterizedTest
    @ValueSource(strings = {"${UNSUBSCRIBE_SECRET}", "too-short"})
    void refusesAnUnsetOrShortSecret(String secret) {
        assertThatThrownBy(() -> new UnsubscribeTokenCodec(secret))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("UNSUBSCRIBE_SECRET");
    }

    @Test
    void acceptsA32ByteSecret() {
        assertThatCode(() -> new UnsubscribeTokenCodec(SECRET)).doesNotThrowAnyException();
    }

    @Test
    void roundTripsTheClaimsExactly() {
        assertThat(codec.read(codec.issue(claims))).isEqualTo(claims);
    }

    @Test
    void tokenDoesNotExposeTheEmail() {
        String token = codec.issue(claims);

        assertThat(token.split("\\.")).hasSize(5);
        for (String part : token.split("\\.")) {
            assertThat(new String(Base64.getUrlDecoder().decode(part), StandardCharsets.ISO_8859_1))
                    .doesNotContainIgnoringCase("jane.doe");
        }
    }

    @Test
    void rejectsATamperedToken() {
        String[] parts = codec.issue(claims).split("\\.");
        char[] ciphertext = parts[3].toCharArray();
        ciphertext[0] = ciphertext[0] == 'A' ? 'B' : 'A';
        parts[3] = new String(ciphertext);

        assertThatThrownBy(() -> codec.read(String.join(".", parts)))
                .isInstanceOf(InvalidUnsubscribeTokenException.class);
    }

    @Test
    void rejectsATokenFromAnotherSecret() {
        String foreign = new UnsubscribeTokenCodec(OTHER_SECRET).issue(claims);

        assertThatThrownBy(() -> codec.read(foreign)).isInstanceOf(InvalidUnsubscribeTokenException.class);
    }

    @Test
    void rejectsATokenMissingTheEmail() {
        String token = Jwts.builder()
                .claim("rid", claims.recipientId().toString())
                .claim("acc", claims.accountId().toString())
                .encryptWith(UnsubscribeTokenCodec.deriveKey(SECRET), Jwts.ENC.A256GCM)
                .compact();

        assertThatThrownBy(() -> codec.read(token)).isInstanceOf(InvalidUnsubscribeTokenException.class);
    }

    @Test
    void rejectsASignedNotEncryptedToken() {
        String signed = Jwts.builder()
                .subject(claims.recipientId().toString())
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)))
                .compact();

        assertThatThrownBy(() -> codec.read(signed)).isInstanceOf(InvalidUnsubscribeTokenException.class);
    }

    @Test
    void refusesToIssueWithoutAnEmail() {
        assertThatThrownBy(() -> codec.issue(new UnsubscribeClaims(UUID.randomUUID(), UUID.randomUUID(), null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "not-a-real-token", "a.b.c", "a.b.c.d.e"})
    void rejectsGarbage(String token) {
        assertThatThrownBy(() -> codec.read(token)).isInstanceOf(InvalidUnsubscribeTokenException.class);
    }
}
