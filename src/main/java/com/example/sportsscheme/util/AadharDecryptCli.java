package com.example.sportsscheme.util;

import java.io.InputStream;
import java.util.Properties;

/**
 * Dev-only CLI: decrypt an aadhar_enc value and print the plaintext Aadhaar.
 *
 * Usage:
 *   java -cp target/classes com.example.sportsscheme.util.AadharDecryptCli <ciphertext>
 *
 * Reads the key from APP_CRYPTO_KEY env var first, then falls back to
 * application.properties (app.crypto.key) on the classpath.
 */
public class AadharDecryptCli {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Usage: AadharDecryptCli <aadhar_enc>");
            System.out.println("  Example: AadharDecryptCli Xw19oKRMmU9NQgOfqGUvFkaCGI3ENdf1sQtd_CPQIoEui8Z7vlco2Q");
            System.exit(1);
        }

        String keyB64 = System.getenv("APP_CRYPTO_KEY");
        if (keyB64 == null || keyB64.isBlank()) {
            Properties p = new Properties();
            try (InputStream in = AadharDecryptCli.class
                    .getClassLoader()
                    .getResourceAsStream("application.properties")) {
                if (in != null) p.load(in);
            }
            keyB64 = p.getProperty("app.crypto.key");
        }

        if (keyB64 == null || keyB64.isBlank()) {
            System.err.println("Could not find app.crypto.key " +
                    "(set APP_CRYPTO_KEY env var or ensure application.properties is on the classpath).");
            System.exit(2);
        }

        CryptoUtil.setKey(keyB64);

        for (String enc : args) {
            try {
                System.out.println(CryptoUtil.dec(enc));
            } catch (Exception e) {
                System.err.println("Failed to decrypt: " + enc + "  ->  " + e.getMessage());
            }
        }
    }
}