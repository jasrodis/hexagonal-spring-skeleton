package io.github.jasrodis.blueprint.support;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import io.github.jasrodis.blueprint.infrastructure.WebSecurityConfiguration;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Mints bearer tokens accepted by the {@code test} profile. Tokens carry no expiry and no issue time, so the
 * output is deterministic and safe to record in contract files.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TestJwt {

    public static String bearer(String subject, String... roles) {
        try {
            SignedJWT jwt = new SignedJWT(
                    new JWSHeader(JWSAlgorithm.HS256),
                    new JWTClaimsSet.Builder().subject(subject).claim("roles", Arrays.asList(roles)).build());
            jwt.sign(new MACSigner(WebSecurityConfiguration.DEV_JWT_SECRET.getBytes(StandardCharsets.UTF_8)));
            return "Bearer " + jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }
}
