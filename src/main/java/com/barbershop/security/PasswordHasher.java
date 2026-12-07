package com.barbershop.security;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Guarda senhas como hash PBKDF2 com sal aleatorio (apenas JDK, sem dependencias).
 * Formato salvo: pbkdf2$iteracoes$sal$hash
 */
public final class PasswordHasher {

	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 120_000;
	private static final int KEY_BITS = 256;
	private static final int SALT_BYTES = 16;
	private static final SecureRandom RANDOM = new SecureRandom();

	private PasswordHasher() {}

	public static String hash(String password) {
		byte[] salt = new byte[SALT_BYTES];
		RANDOM.nextBytes(salt);
		byte[] key = derive(password, salt, ITERATIONS);
		return "pbkdf2$" + ITERATIONS + "$" + encode(salt) + "$" + encode(key);
	}

	public static boolean matches(String password, String stored) {
		String[] parts = stored.split("\\$");
		if (parts.length != 4 || !parts[0].equals("pbkdf2")) {
			return false;
		}
		int iterations = Integer.parseInt(parts[1]);
		byte[] salt = Base64.getDecoder().decode(parts[2]);
		byte[] expected = Base64.getDecoder().decode(parts[3]);
		byte[] actual = derive(password, salt, iterations);
		return MessageDigest.isEqual(expected, actual);
	}

	private static byte[] derive(String password, byte[] salt, int iterations) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS);
			return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException("Algoritmo de hash indisponivel", e);
		}
	}

	private static String encode(byte[] bytes) {
		return new String(Base64.getEncoder().encode(bytes), StandardCharsets.US_ASCII);
	}
}
