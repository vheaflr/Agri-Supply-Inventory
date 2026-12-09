/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agriculturalsupplyinventory;

import java.io.IOException;
import java.nio.file.*;
import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class UserManager {

    private static final Path FILE = Paths.get("users.txt");
    private static final int ITERATIONS = 65536;
    private static final int KEY_LENGTH = 256;

    public boolean register(String username, char[] password)
            throws Exception {

        if (usernameExists(username)) {
            return false;
        }

        byte[] salt = new byte[16];
        SecureRandom random = new SecureRandom();
        random.nextBytes(salt);

        byte[] hash = hashPassword(password, salt);

        String record = username + "\t"
                + Base64.getEncoder().encodeToString(salt) + "\t"
                + Base64.getEncoder().encodeToString(hash)
                + System.lineSeparator();

        Files.write(FILE, record.getBytes("UTF-8"),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);

        return true;
    }

    public boolean login(String username, char[] password)
            throws Exception {

        if (!Files.exists(FILE)) {
            return false;
        }

        for (String line : Files.readAllLines(FILE)) {

            String[] parts = line.split("\t");

            if (parts.length == 3
                    && parts[0].equals(username)) {

                byte[] salt =
                        Base64.getDecoder().decode(parts[1]);

                byte[] savedHash =
                        Base64.getDecoder().decode(parts[2]);

                byte[] enteredHash =
                        hashPassword(password, salt);

                return MessageDigest.isEqual(
                        savedHash, enteredHash);
            }
        }

        return false;
    }

    private boolean usernameExists(String username)
            throws IOException {

        if (!Files.exists(FILE)) {
            return false;
        }

        for (String line : Files.readAllLines(FILE)) {

            String[] parts = line.split("\t");

            if (parts.length == 3
                    && parts[0].equals(username)) {
                return true;
            }
        }

        return false;
    }

    private byte[] hashPassword(char[] password, byte[] salt)
            throws Exception {

        PBEKeySpec spec =
                new PBEKeySpec(password, salt,
                        ITERATIONS, KEY_LENGTH);

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
        
    }
    public boolean accountExists(String username) throws IOException {

    if (!Files.exists(FILE)) {
        return false;
    }

    for (String line : Files.readAllLines(FILE)) {

        String[] parts = line.split("\t");

        if (parts.length == 3 && parts[0].equals(username)) {
            return true;
        }
    }

    return false;
}
    
}
