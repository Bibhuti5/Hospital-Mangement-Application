package com.example.hospital.common.security;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Utility methods for parsing RSA public keys from PEM strings.
 */
public class PemUtils {

    /**
     * Parses an RSA public key from an X.509 SubjectPublicKeyInfo PEM string.
     * @param pem PEM contents including header/footer
     * @return RSAPublicKey instance
     */
    public static RSAPublicKey parseRsaPublicKey(String pem) {
        try {
            String normalized = pem.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.getDecoder().decode(normalized.getBytes(StandardCharsets.US_ASCII));
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(der);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey pk = kf.generatePublic(keySpec);
            return (RSAPublicKey) pk;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid RSA public key PEM", e);
        }
    }
}