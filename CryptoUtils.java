package INFO.capolavoro;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

import java.nio.file.Files;
import java.nio.file.Paths;

import java.security.SecureRandom;

import java.util.Base64;

public class CryptoUtils {

    // Genera chiave AES dalla password
    public static SecretKey createKey(String password) throws Exception {

        byte[] salt = "123456789abcdef".getBytes();

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                65536,
                128
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] keyBytes = factory.generateSecret(spec).getEncoded();

        return new SecretKeySpec(keyBytes, "AES");
    }

    // CIFRATURA
    public static void encryptFile(String inputFile,
                                   String outputFile,
                                   String password) throws Exception {

        SecretKey key = createKey(password);

        Cipher cipher =
                Cipher.getInstance("AES/CBC/PKCS5Padding");

        // Genera IV casuale
        byte[] iv = new byte[16];

        SecureRandom random = new SecureRandom();

        random.nextBytes(iv);

        IvParameterSpec ivSpec = new IvParameterSpec(iv);

        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

        // Legge file
        byte[] fileData =
                Files.readAllBytes(Paths.get(inputFile));

        // Cripta
        byte[] encryptedData =
                cipher.doFinal(fileData);

        // Unisce IV + dati criptati
        byte[] combined =
                new byte[iv.length + encryptedData.length];

        System.arraycopy(iv, 0,
                combined, 0,
                iv.length);

        System.arraycopy(encryptedData, 0,
                combined, iv.length,
                encryptedData.length);

        // Base64
        String encoded =
                Base64.getEncoder().encodeToString(combined);

        Files.write(Paths.get(outputFile),
                encoded.getBytes());

        System.out.println("File criptato!");
    }

    // DECIFRATURA
    public static void decryptFile(String inputFile,
                                   String outputFile,
                                   String password) throws Exception {

        SecretKey key = createKey(password);

        String encoded =
                new String(Files.readAllBytes(Paths.get(inputFile)));

        byte[] combined =
                Base64.getDecoder().decode(encoded);

        // Estrae IV
        byte[] iv = new byte[16];

        byte[] encryptedData =
                new byte[combined.length - 16];

        System.arraycopy(combined, 0,
                iv, 0, 16);

        System.arraycopy(combined, 16,
                encryptedData, 0,
                encryptedData.length);

        Cipher cipher =
                Cipher.getInstance("AES/CBC/PKCS5Padding");

        IvParameterSpec ivSpec =
                new IvParameterSpec(iv);

        cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);

        // Decripta
        byte[] decryptedData =
                cipher.doFinal(encryptedData);

        Files.write(Paths.get(outputFile),
                decryptedData);

        System.out.println("File decriptato!");
    }
}