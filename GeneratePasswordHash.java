import com.safenest.util.PasswordHasher;

public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = "password123";
        String hashedPassword = PasswordHasher.hashPassword(password);

        System.out.println("======================================");
        System.out.println("Password: " + password);
        System.out.println("Hashed: " + hashedPassword);
        System.out.println("======================================");
        System.out.println("\nRun this SQL in SSMS:");
        System.out.println(
                "UPDATE Users SET password_hash = '" + hashedPassword + "' WHERE email = 'sameeramjad202@gmail.com';");
        System.out.println("\nOr use this value directly:");
        System.out.println(hashedPassword);
    }
}
