package Utilidades;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtil {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 65536;
    private static final int LONGITUD_HASH = 256;
    private static final int LONGITUD_SALT = 16;

    private PasswordUtil() {
    }

    // cifra la contraseña, se guarda como iteraciones:salt:hash
    public static String cifrar(String password) {

        byte[] salt = new byte[LONGITUD_SALT];
        new SecureRandom().nextBytes(salt);

        byte[] hash = generarHash(password.toCharArray(), salt, ITERACIONES);

        return ITERACIONES + ":"
                + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    // comprueba la contraseña escrita con la guardada en la bd
    public static boolean comprobar(String password, String guardada) {

        if (password == null || guardada == null) {
            return false;
        }

        String[] partes = guardada.split(":");

        if (partes.length != 3) {
            return false;
        }

        try {
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] hashGuardado = Base64.getDecoder().decode(partes[2]);

            byte[] hash = generarHash(password.toCharArray(), salt, iteraciones);

            // comparacion en tiempo constante
            return MessageDigest.isEqual(hash, hashGuardado);

        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] generarHash(char[] password, byte[] salt, int iteraciones) {

        try {
            KeySpec spec = new PBEKeySpec(password, salt, iteraciones, LONGITUD_HASH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITMO);

            return factory.generateSecret(spec).getEncoded();

        } catch (Exception e) {
            throw new IllegalStateException("Error al cifrar la contraseña", e);
        }
    }
}
