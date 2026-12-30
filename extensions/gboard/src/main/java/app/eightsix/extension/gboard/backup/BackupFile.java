package app.eightsix.extension.gboard.backup;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;

import javax.crypto.AEADBadTagException;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** The file of a backup. With a password, it starts with a mark, a salt and a nonce. Without one, it is a ZIP file. */
final class BackupFile {
    private static final byte[] MARK = "EIGHTSIX1".getBytes(StandardCharsets.US_ASCII);
    private static final int SALT_BYTES = 16;
    private static final int NONCE_BYTES = 12;
    private static final int TAG_BITS = 128;
    private static final int KEY_BITS = 256;
    private static final int ITERATIONS = 310_000;

    private BackupFile() {
    }

    static final class WrongPasswordException extends IOException {
        WrongPasswordException(Throwable cause) {
            super("The password is wrong, or the file is damaged", cause);
        }
    }

    static boolean isEncrypted(byte[] file) {
        return file.length > MARK.length && Arrays.equals(Arrays.copyOf(file, MARK.length), MARK);
    }

    static byte[] encrypt(byte[] content, char[] password) throws IOException {
        byte[] random = new byte[SALT_BYTES + NONCE_BYTES];
        new SecureRandom().nextBytes(random);
        try {
            ByteArrayOutputStream file = new ByteArrayOutputStream();
            file.write(MARK);
            file.write(random);
            file.write(cipher(Cipher.ENCRYPT_MODE, random, password).doFinal(content));
            return file.toByteArray();
        } catch (GeneralSecurityException exception) {
            throw new IOException(exception);
        }
    }

    static byte[] decrypt(byte[] file, char[] password) throws IOException {
        int start = MARK.length + SALT_BYTES + NONCE_BYTES;
        if (file.length < start) throw new IOException("The file is incomplete");
        try {
            return cipher(Cipher.DECRYPT_MODE, Arrays.copyOfRange(file, MARK.length, start), password)
                    .doFinal(file, start, file.length - start);
        } catch (AEADBadTagException exception) {
            throw new WrongPasswordException(exception);
        } catch (GeneralSecurityException exception) {
            throw new IOException(exception);
        }
    }

    private static Cipher cipher(int mode, byte[] random, char[] password) throws GeneralSecurityException {
        byte[] salt = Arrays.copyOf(random, SALT_BYTES);
        byte[] key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(new PBEKeySpec(password, salt, ITERATIONS, KEY_BITS))
                .getEncoded();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(mode, new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(TAG_BITS, random, SALT_BYTES, NONCE_BYTES));
        return cipher;
    }
}
