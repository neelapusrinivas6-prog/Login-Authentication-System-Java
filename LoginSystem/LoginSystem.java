import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;
import java.util.Base64;
import java.io.*;

public class LoginSystem {

    static SecretKeySpec secretKey;
    static final String FILE_NAME = "users.dat";

    public static void main(String[] args) {

        try {
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter Master Key: ");
            String masterKey = scanner.nextLine();
            secretKey = generateKey(masterKey);

            while(true){
                System.out.println("\nLOGIN SYSTEM");
                System.out.println("1 Sign Up");
                System.out.println("2 Log In");
                System.out.println("3 Exit");
                System.out.print("Enter choice: ");
                int choice = scanner.nextInt();
                scanner.nextLine();

                switch(choice){
                    case 1:
                        signUp(scanner);
                        break;
                    case 2:
                        logIn(scanner);
                        break;
                    case 3:
                        System.out.println("Exiting...");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice");
                }
            }

        } catch(Exception e){
            System.out.println("Error: "+e.getMessage());
        }
    }

    static SecretKeySpec generateKey(String password) throws Exception {
        byte[] key = password.getBytes("UTF-8");
        MessageDigest sha = MessageDigest.getInstance("SHA-1");
        key = sha.digest(key);
        key = Arrays.copyOf(key, 16);
        return new SecretKeySpec(key, "AES");
    }

    static void signUp(Scanner scanner) throws Exception {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        String data = username + "," + password;
        String encrypted = encrypt(data);

        FileWriter writer = new FileWriter(FILE_NAME,true);
        writer.write(encrypted+"\n");
        writer.close();

        System.out.println("Signup successful!");
    }

    static void logIn(Scanner scanner) throws Exception {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        File file = new File(FILE_NAME);
        if(!file.exists()){
            System.out.println("No users found. Sign up first.");
            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME));
        String line;
        boolean success = false;
        while((line = reader.readLine()) != null){
            String decrypted = decrypt(line);
            String[] parts = decrypted.split(",");
            if(parts[0].equals(username) && parts[1].equals(password)){
                success = true;
                break;
            }
        }
        reader.close();

        if(success) System.out.println("Login successful!");
        else System.out.println("Invalid credentials!");
    }

    static String encrypt(String data) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);
        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    static String decrypt(String encrypted) throws Exception{
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, secretKey);
        return new String(cipher.doFinal(Base64.getDecoder().decode(encrypted)));
    }
}