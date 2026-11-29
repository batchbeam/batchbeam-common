package com.batchbeam.common.unsubscribe;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.UUID;

/**
 * The one definition of the unsubscribe link token, shared by the worker (issues) and the api (reads).
 * <p>
 * Format: JWE, {@code dir} + {@code A256GCM}, claims {@code rid} (recipient id), {@code acc} (account id),
 * {@code em} (email, exactly as on the recipient row). Encrypted so the email isn't readable in link-scanner
 * or proxy logs; authenticated, so it can't be altered. No expiry: unsubscribing is idempotent, and the law
 * only sets a 30-day minimum. The AES key is HMAC-SHA256(UNSUBSCRIBE_SECRET, {@link #KEY_CONTEXT}).
 * <p>
 * No expiry also means rotating UNSUBSCRIBE_SECRET invalidates every link already sent: before the first
 * rotation with real recipients, make {@link #read} accept the previous secret too.
 */
public final class UnsubscribeTokenCodec {

    public static final int MIN_SECRET_BYTES = 32;
    static final String KEY_CONTEXT = "broadcastmail/unsubscribe/enc";

    private final SecretKey key;

    /** @throws IllegalStateException when the secret is unset (still a "${...}" placeholder) or shorter than 32 bytes */
    public UnsubscribeTokenCodec(String secret) {
        if (secret == null || secret.contains("${") || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("UNSUBSCRIBE_SECRET must be set to at least " + MIN_SECRET_BYTES + " bytes");
        }
        this.key = deriveKey(secret);
    }

    public String issue(UnsubscribeClaims claims) {
        return Jwts.builder()
                .claim("rid", required(claims.recipientId()).toString())
                .claim("acc", required(claims.accountId()).toString())
                .claim("em", required(claims.email()))
                .encryptWith(key, Jwts.ENC.A256GCM)
                .compact();
    }

    /** @throws InvalidUnsubscribeTokenException when the token is malformed, altered, from another secret or missing a claim */
    public UnsubscribeClaims read(String token) {
        try {
            Claims claims = Jwts.parser()
                    .decryptWith(key)
                    .build()
                    .parseEncryptedClaims(required(token))
                    .getPayload();
            return new UnsubscribeClaims(
                    UUID.fromString(required(claims.get("rid", String.class))),
                    UUID.fromString(required(claims.get("acc", String.class))),
                    required(claims.get("em", String.class)));
        } catch (JwtException | IllegalArgumentException e) {
            throw new InvalidUnsubscribeTokenException(e);
        }
    }

    static SecretKey deriveKey(String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return new SecretKeySpec(mac.doFinal(KEY_CONTEXT.getBytes(StandardCharsets.UTF_8)), "AES");
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HmacSHA256 unavailable", e);
        }
    }

    private static <T> T required(T value) {
        if (value == null || (value instanceof String s && s.isBlank())) {
            throw new IllegalArgumentException("Invalid unsubscribe token: missing value");
        }
        return value;
    }
}
